
package com.example.demo.controller;

import com.example.demo.entity.AkunPengguna;
import com.example.demo.repository.AkunPenggunaRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Controller
public class ProfilController {

    // OOP: ENCAPSULATION - membatasi akses internal
    private static final int KUOTA_MAKSIMAL = 4;

    // OOP: ENCAPSULATION - membatasi akses internal
    private final AkunPenggunaRepository akunRepository;
    // OOP: ENCAPSULATION - membatasi akses internal
    private final JdbcTemplate jdbcTemplate;

    public ProfilController(
            AkunPenggunaRepository akunRepository,
            JdbcTemplate jdbcTemplate) {
        this.akunRepository = akunRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/profil")
    public String profil(Model model, HttpSession session) {

        if (!"MEMBER".equals(session.getAttribute("loginRole"))) {
            return "redirect:/login";
        }
        String emailUser = (String) session.getAttribute("loginEmail");

        // Ambil akun anggota dari database
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        AkunPengguna akun = akunRepository.findByEmail(emailUser)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Akun pengguna tidak ditemukan"));

        Long idPengguna = akun.getIdPengguna();

        // Hitung buku yang sedang dipinjam/disetujui
        Integer kuotaAktif = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM riwayat_peminjaman
                        WHERE id_pengguna = ?
                          AND status IN ('DISETUJUI', 'DIPINJAM', 'MENUNGGU_KEMBALI')
                        """,
                Integer.class,
                idPengguna);

        // Hitung buku yang masih menunggu verifikasi
        Integer kuotaMenunggu = jdbcTemplate.queryForObject(
                """
                        SELECT COUNT(*)
                        FROM detail_pengajuan d
                        JOIN pengajuan_peminjaman p
                          ON p.id_pengajuan = d.id_pengajuan
                        WHERE p.id_pengguna = ?
                          AND p.status = 'MENUNGGU'
                        """,
                Integer.class,
                idPengguna);

        int bukuDipinjam = kuotaAktif + kuotaMenunggu;

        // Daftar peminjaman aktif + pengajuan menunggu
        List<Map<String, Object>> peminjamanAktif = jdbcTemplate.queryForList(
                """
                        SELECT
                            b.judul,
                            b.penulis,
                            b.cover_url,
                            TO_CHAR(p.tanggal_pengajuan, 'DD Mon YYYY')
                                AS tanggal_pengajuan,
                            '—' AS tanggal_pinjam,
                            '—' AS tanggal_jatuh_tempo,
                            'MENUNGGU' AS status,
                            'menunggu' AS status_class,
                            'Menunggu pemeriksaan pustakawan'
                                AS informasi_pengembalian
                        FROM detail_pengajuan d
                        JOIN pengajuan_peminjaman p
                          ON p.id_pengajuan = d.id_pengajuan
                        JOIN buku b
                          ON b.id_buku = d.id_buku
                        WHERE p.id_pengguna = ?
                          AND p.status = 'MENUNGGU'

                        UNION ALL

                        SELECT
                            b.judul,
                            b.penulis,
                            b.cover_url,
                            TO_CHAR(r.tanggal_pengajuan, 'DD Mon YYYY')
                                AS tanggal_pengajuan,
                            COALESCE(
                                TO_CHAR(r.tanggal_pinjam, 'DD Mon YYYY'), '—'
                            ) AS tanggal_pinjam,
                            COALESCE(
                                TO_CHAR(r.tanggal_jatuh_tempo, 'DD Mon YYYY'), '—'
                            ) AS tanggal_jatuh_tempo,
                            r.status,
                            CASE
                                WHEN r.status = 'MENUNGGU_KEMBALI' THEN 'menunggu'
                                WHEN r.status = 'DIPINJAM' THEN 'dipinjam'
                                ELSE 'disetujui'
                            END AS status_class,
                            CASE
                                WHEN r.status = 'MENUNGGU_KEMBALI' THEN 'Menunggu validasi pustakawan'
                                WHEN r.status = 'DIPINJAM'
                                    THEN 'Kembalikan paling lambat ' ||
                                         TO_CHAR(r.tanggal_jatuh_tempo, 'DD Mon YYYY')
                                ELSE 'Peminjaman telah disetujui'
                            END AS informasi_pengembalian
                        FROM riwayat_peminjaman r
                        JOIN buku b ON b.id_buku = r.id_buku
                        WHERE r.id_pengguna = ?
                          AND r.status IN ('DISETUJUI', 'DIPINJAM', 'MENUNGGU_KEMBALI')

                        ORDER BY tanggal_pengajuan DESC
                        """,
                idPengguna,
                idPengguna);

        // Daftar peminjaman yang sudah selesai atau ditolak
        List<Map<String, Object>> riwayatPeminjaman = jdbcTemplate.queryForList(
                """
                        SELECT
                            b.judul,
                            b.penulis,
                            b.cover_url,
                            TO_CHAR(r.tanggal_pengajuan, 'DD Mon YYYY')
                                AS tanggal_pengajuan,
                            COALESCE(
                                TO_CHAR(r.tanggal_pinjam, 'DD Mon YYYY'), '—'
                            ) AS tanggal_pinjam,
                            COALESCE(
                                TO_CHAR(r.tanggal_jatuh_tempo, 'DD Mon YYYY'), '—'
                            ) AS tanggal_jatuh_tempo,
                            r.status,
                            CASE
                                WHEN r.status = 'DITOLAK' THEN 'ditolak'
                                ELSE 'dikembalikan'
                            END AS status_class,
                            CASE
                                WHEN r.status = 'DITOLAK'
                                    THEN 'Pengajuan tidak disetujui'
                                ELSE 'Dikembalikan ' ||
                                     COALESCE(
                                         TO_CHAR(r.tanggal_kembali, 'DD Mon YYYY'),
                                         '—'
                                     )
                            END AS informasi_pengembalian
                        FROM riwayat_peminjaman r
                        JOIN buku b ON b.id_buku = r.id_buku
                        WHERE r.id_pengguna = ?
                          AND r.status IN ('DITOLAK', 'DIKEMBALIKAN')
                        ORDER BY r.tanggal_pengajuan DESC
                        """,
                idPengguna);

        // Data profil
        model.addAttribute("akun", akun);
        model.addAttribute(
                "nomorAnggota",
                String.format("AGT-%04d", idPengguna));

        model.addAttribute("kuotaMaksimal", KUOTA_MAKSIMAL);
        model.addAttribute("bukuDipinjam", bukuDipinjam);
        model.addAttribute(
                "sisaKuota",
                Math.max(0, KUOTA_MAKSIMAL - bukuDipinjam));

        model.addAttribute("totalDenda", 0);

        String inisial = "";
        if (akun.getNamaLengkap() != null) {
            String[] nama = akun.getNamaLengkap().trim().split("\\s+");
            inisial = nama[0].substring(0, 1).toUpperCase();

            if (nama.length > 1) {
                inisial += nama[nama.length - 1]
                        .substring(0, 1).toUpperCase();
            }
        }

        model.addAttribute("inisial", inisial);

        if (akun.getTanggalDaftar() != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(
                    "dd MMM yyyy",
                    new Locale("id", "ID"));

            model.addAttribute(
                    "tanggalDaftarTampil",
                    akun.getTanggalDaftar().format(formatter));
        } else {
            model.addAttribute("tanggalDaftarTampil", "—");
        }

        model.addAttribute("peminjamanAktif", peminjamanAktif);
        model.addAttribute("riwayatPeminjaman", riwayatPeminjaman);

        return "profil";
    }
}
