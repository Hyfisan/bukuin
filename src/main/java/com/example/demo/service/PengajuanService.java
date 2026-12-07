package com.example.demo.service;

import com.example.demo.repository.BukuRepository;
import org.springframework.stereotype.Service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class PengajuanService {

    // OOP: ENCAPSULATION - membatasi akses internal
    private final JdbcTemplate jdbcTemplate;
    // OOP: ENCAPSULATION - membatasi akses internal
    private final BukuRepository bukuRepository;

    // OOP: ENCAPSULATION - membatasi akses internal
    private static final int MAKSIMAL_BUKU = 4;

    public PengajuanService(
            JdbcTemplate jdbcTemplate,
            BukuRepository bukuRepository) {

        this.jdbcTemplate = jdbcTemplate;
        this.bukuRepository = bukuRepository;
    }

    public List<Map<String, Object>> getBukuTersedia() {
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        return bukuRepository.findBukuTersedia();
    }

    public List<Map<String, Object>> getBukuPilihan(List<Long> ids) {
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        return bukuRepository.findBukuByIds(ids);
    }

    public Map<String, Object> getRingkasan(String email) {

        Map<String, Object> pengguna = jdbcTemplate.queryForMap(
                """
                        SELECT id_pengguna, nama_lengkap
                        FROM akun_pengguna
                        WHERE email = ?
                        """,
                email);

        Long idPengguna = ((Number) pengguna.get("id_pengguna")).longValue();

        Integer kuotaAktif = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM riwayat_peminjaman
                        WHERE id_pengguna = ?
                          AND status IN ('DISETUJUI', 'DIPINJAM', 'MENUNGGU_KEMBALI')
                        """,
                Integer.class,
                idPengguna);

        Integer kuotaMenunggu = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM detail_pengajuan d
                        JOIN pengajuan_peminjaman p
                          ON d.id_pengajuan = p.id_pengajuan
                        WHERE p.id_pengguna = ?
                          AND p.status = 'MENUNGGU'
                        """,
                Integer.class,
                idPengguna);

        int terpakai = kuotaAktif + kuotaMenunggu;

        // OOP: POLYMORPHISM - tipe interface dengan implementasi konkret
        Map<String, Object> hasil = new HashMap<>();

        hasil.put("nama", pengguna.get("nama_lengkap"));
        hasil.put("kuotaAktif", kuotaAktif);
        hasil.put("kuotaMaksimal", MAKSIMAL_BUKU);
        hasil.put("kuotaTerpakai", terpakai);
        hasil.put("sisaKuota", Math.max(0, MAKSIMAL_BUKU - terpakai));
        hasil.put("statusKeanggotaan", "Aktif");

        return hasil;
    }

    @Transactional
    public void kirimPengajuan(String email, List<Long> ids) {

        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException(
                    "Pilih minimal satu buku.");
        }

        // Hilangkan ID duplikat
        List<Long> bukuIds = ids.stream()
                .distinct()
                .toList();

        if (bukuIds.size() != ids.size()) {
            throw new IllegalArgumentException(
                    "Terdapat buku yang dipilih lebih dari satu kali.");
        }

        if (bukuIds.size() > MAKSIMAL_BUKU) {
            throw new IllegalArgumentException(
                    "Maksimal pengajuan adalah 4 buku.");
        }

        Long idPengguna = jdbcTemplate.queryForObject(
                """
                        SELECT id_pengguna
                        FROM akun_pengguna
                        WHERE email = ?
                        """,
                Long.class,
                email);

        Map<String, Object> ringkasan = getRingkasan(email);

        int sisaKuota = (int) ringkasan.get("sisaKuota");

        if (bukuIds.size() > sisaKuota) {
            throw new IllegalArgumentException(
                    "Kuota peminjaman tidak mencukupi.");
        }

        // Kunci baris buku selama validasi transaksi
        String placeholders = String.join(
                ",", Collections.nCopies(bukuIds.size(), "?"));

        List<Map<String, Object>> bukuValid = jdbcTemplate.queryForList(
                """
                        SELECT id_buku, stok_tersedia
                        FROM buku
                        WHERE id_buku IN (%s)
                        FOR UPDATE
                        """.formatted(placeholders),
                bukuIds.toArray());

        if (bukuValid.size() != bukuIds.size()) {
            throw new IllegalArgumentException(
                    "Beberapa buku tidak ditemukan.");
        }

        for (Map<String, Object> buku : bukuValid) {

            int stok = ((Number) buku.get("stok_tersedia")).intValue();

            if (stok <= 0) {
                throw new IllegalArgumentException(
                        "Ada buku yang stoknya sudah habis.");
            }
        }

        // Simpan pengajuan utama
        Long idPengajuan = jdbcTemplate.queryForObject(
                """
                        INSERT INTO pengajuan_peminjaman
                            (id_pengguna, status)
                        VALUES (?, 'MENUNGGU')
                        RETURNING id_pengajuan
                        """,
                Long.class,
                idPengguna);

        // Simpan seluruh buku dalam satu pengajuan
        for (Long idBuku : bukuIds) {

            jdbcTemplate.update(
                    """
                            INSERT INTO detail_pengajuan
                                (id_pengajuan, id_buku)
                            VALUES (?, ?)
                            """,
                    idPengajuan,
                    idBuku);
        }
    }
}
