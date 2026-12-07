package com.example.demo.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class AdminPeminjamanService {
    // OOP: ENCAPSULATION - membatasi akses internal
    private final JdbcTemplate jdbcTemplate;

    public AdminPeminjamanService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean isAdmin(String email) {
        Integer jumlah = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM akun_pengguna WHERE email = ? AND role = 'ADMIN'",
                Integer.class, email);
        return jumlah != null && jumlah > 0;
    }

    public List<Map<String, Object>> daftarMenunggu() {
        return jdbcTemplate.queryForList("""
                SELECT p.id_pengajuan, p.id_pengguna,
                       a.nama_lengkap, b.judul AS buku,
                       b.cover_url, TO_CHAR(p.tanggal_pengajuan, 'DD Mon YYYY') AS tanggal_pengajuan_tampil,
                       COUNT(d.id_detail) OVER (PARTITION BY p.id_pengajuan) AS jumlah_buku
                FROM pengajuan_peminjaman p
                JOIN akun_pengguna a ON a.id_pengguna = p.id_pengguna
                JOIN detail_pengajuan d ON d.id_pengajuan = p.id_pengajuan
                JOIN buku b ON b.id_buku = d.id_buku
                WHERE p.status = 'MENUNGGU'
                ORDER BY p.tanggal_pengajuan ASC, p.id_pengajuan ASC
                """);
    }

    public Map<String, Object> detailPengajuan(long idPengajuan) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList("""
                SELECT p.id_pengajuan, p.tanggal_pengajuan,
                       TO_CHAR(p.tanggal_pengajuan, 'DD Mon YYYY') AS tanggal_pengajuan_tampil, p.status,
                       a.id_pengguna, a.nama_lengkap, a.email, a.role,
                       b.id_buku, b.judul, b.penulis, b.kategori, b.isbn,
                       b.lokasi_rak, b.cover_url, b.stok_tersedia,
                       (SELECT COUNT(*) FROM riwayat_peminjaman r
                        WHERE r.id_pengguna = a.id_pengguna
                          AND r.status IN ('DISETUJUI','DIPINJAM','MENUNGGU_KEMBALI')) AS kuota_aktif,
                       (SELECT COUNT(*) FROM detail_pengajuan d2
                        JOIN pengajuan_peminjaman p2 ON p2.id_pengajuan=d2.id_pengajuan
                        WHERE p2.id_pengguna=a.id_pengguna AND p2.status='MENUNGGU') AS kuota_menunggu
                FROM pengajuan_peminjaman p
                JOIN akun_pengguna a ON a.id_pengguna=p.id_pengguna
                JOIN detail_pengajuan d ON d.id_pengajuan=p.id_pengajuan
                JOIN buku b ON b.id_buku=d.id_buku
                WHERE p.id_pengajuan=?
                ORDER BY b.judul
                """, idPengajuan);
        if (rows.isEmpty())
            throw new IllegalArgumentException("Pengajuan tidak ditemukan.");
        return Map.of("pengajuan", rows.get(0), "buku", rows);
    }

    // Abstraction, Ketika AdminPeminjamanController.java ingin menyetujui
    // peminjaman, controller cukup memanggil: service.setujui(id); Controller tidak
    // perlu mengetahui seluruh proses query database, perubahan status, dan
    // pengurangan stok buku.
    // Abstraksi yang ada menggunakan interface dan pemisahan tanggung jawab antara
    // controller, service, dan repository.
    @Transactional
    public void setujui(long idPengajuan) {
        Map<String, Object> pengajuan = jdbcTemplate.queryForMap("""
                SELECT id_pengajuan, id_pengguna, status
                FROM pengajuan_peminjaman WHERE id_pengajuan=? FOR UPDATE
                """, idPengajuan);
        if (!"MENUNGGU".equals(pengajuan.get("status")))
            throw new IllegalArgumentException("Pengajuan ini sudah diproses.");

        long idPengguna = ((Number) pengajuan.get("id_pengguna")).longValue();
        List<Map<String, Object>> buku = jdbcTemplate.queryForList("""
                SELECT b.id_buku, b.stok_tersedia
                FROM detail_pengajuan d JOIN buku b ON b.id_buku=d.id_buku
                WHERE d.id_pengajuan=? ORDER BY b.id_buku FOR UPDATE OF b
                """, idPengajuan);
        if (buku.isEmpty())
            throw new IllegalArgumentException("Pengajuan tidak memiliki buku.");

        for (Map<String, Object> item : buku) {
            int stok = ((Number) item.get("stok_tersedia")).intValue();
            if (stok < 1)
                throw new IllegalArgumentException(
                        "Stok salah satu buku sudah habis. Pengajuan tidak dapat disetujui.");
        }

        for (Map<String, Object> item : buku) {
            long idBuku = ((Number) item.get("id_buku")).longValue();
            jdbcTemplate.update(
                    "UPDATE buku SET stok_tersedia = stok_tersedia - 1 WHERE id_buku=? AND stok_tersedia > 0", idBuku);
            jdbcTemplate.update("""
                    INSERT INTO riwayat_peminjaman
                        (id_pengguna, id_buku, tanggal_pengajuan, tanggal_pinjam,
                         tanggal_jatuh_tempo, status)
                    VALUES (?, ?, (SELECT tanggal_pengajuan FROM pengajuan_peminjaman WHERE id_pengajuan=?),
                            NULL, NULL, 'DISETUJUI')
                    """, idPengguna, idBuku, idPengajuan);
        }
        jdbcTemplate.update("UPDATE pengajuan_peminjaman SET status='DISETUJUI' WHERE id_pengajuan=?", idPengajuan);
    }

    @Transactional
    public void tolak(long idPengajuan) {
        Map<String, Object> pengajuan = jdbcTemplate.queryForMap("""
                SELECT id_pengajuan, id_pengguna, status
                FROM pengajuan_peminjaman WHERE id_pengajuan=? FOR UPDATE
                """, idPengajuan);
        if (!"MENUNGGU".equals(pengajuan.get("status")))
            throw new IllegalArgumentException("Pengajuan ini sudah diproses.");

        long idPengguna = ((Number) pengajuan.get("id_pengguna")).longValue();
        jdbcTemplate.update("""
                INSERT INTO riwayat_peminjaman (id_pengguna, id_buku, tanggal_pengajuan, status)
                SELECT ?, d.id_buku, p.tanggal_pengajuan, 'DITOLAK'
                FROM detail_pengajuan d
                JOIN pengajuan_peminjaman p ON p.id_pengajuan=d.id_pengajuan
                WHERE p.id_pengajuan=?
                """, idPengguna, idPengajuan);
        jdbcTemplate.update("UPDATE pengajuan_peminjaman SET status='DITOLAK' WHERE id_pengajuan=?", idPengajuan);
    }

    public List<Map<String, Object>> daftarTransaksi() {
        return jdbcTemplate.queryForList(
                """
                        SELECT r.id_transaksi_kelola AS id, a.id_pengguna, a.nama_lengkap, b.judul AS buku,
                               CASE WHEN r.status='DISETUJUI' THEN '—' ELSE COALESCE(TO_CHAR(r.tanggal_pinjam,'DD Mon YYYY'),'—') END AS pinjam,
                               CASE WHEN r.status='DISETUJUI' THEN '—' ELSE COALESCE(TO_CHAR(r.tanggal_jatuh_tempo,'DD Mon YYYY'),'—') END AS tempo,
                               r.status, r.tanggal_pengajuan AS urutan
                        FROM riwayat_peminjaman r JOIN akun_pengguna a ON a.id_pengguna=r.id_pengguna JOIN buku b ON b.id_buku=r.id_buku
                        UNION ALL
                        SELECT p.id_pengajuan, a.id_pengguna, a.nama_lengkap, b.judul, '—', '—', p.status, p.tanggal_pengajuan
                        FROM pengajuan_peminjaman p JOIN akun_pengguna a ON a.id_pengguna=p.id_pengguna
                        JOIN detail_pengajuan d ON d.id_pengajuan=p.id_pengajuan JOIN buku b ON b.id_buku=d.id_buku
                        WHERE p.status='MENUNGGU'
                        ORDER BY urutan DESC, id DESC
                        """);
    }

    @Transactional
    public void ubahStatus(long id, String tujuan) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT status,id_buku FROM riwayat_peminjaman WHERE id_transaksi_kelola=? FOR UPDATE", id);
        if (rows.isEmpty())
            throw new IllegalArgumentException("Transaksi tidak ditemukan.");
        String awal = (String) rows.get(0).get("status");
        if ("DISETUJUI".equals(awal) && "DIPINJAM".equals(tujuan)) {
            jdbcTemplate.update(
                    "UPDATE riwayat_peminjaman SET status=?, tanggal_pinjam=CURRENT_DATE, tanggal_jatuh_tempo=CURRENT_DATE+7 WHERE id_transaksi_kelola=?",
                    tujuan, id);
        } else if ("DIPINJAM".equals(awal) && "MENUNGGU_KEMBALI".equals(tujuan)) {
            jdbcTemplate.update("UPDATE riwayat_peminjaman SET status=? WHERE id_transaksi_kelola=?", tujuan, id);
        } else if (("DIPINJAM".equals(awal) || "MENUNGGU_KEMBALI".equals(awal)) && "DIKEMBALIKAN".equals(tujuan)) {
            jdbcTemplate.update(
                    "UPDATE riwayat_peminjaman SET status=?, tanggal_kembali=CURRENT_DATE WHERE id_transaksi_kelola=?",
                    tujuan, id);
            jdbcTemplate.update("UPDATE buku SET stok_tersedia=stok_tersedia+1 WHERE id_buku=?",
                    rows.get(0).get("id_buku"));
        } else
            throw new IllegalArgumentException("Perubahan status tidak diizinkan. Muat ulang halaman.");
    }
}
