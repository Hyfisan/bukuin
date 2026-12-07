package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifikasi")
public class NotifikasiController {
    private final JdbcTemplate jdbc; // OOP: ENCAPSULATION - dependensi internal.
    public NotifikasiController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    private String emailAnggota(HttpSession session) { // OOP: ABSTRACTION - menyembunyikan pemeriksaan akses.
        Object email = session.getAttribute("loginEmail");
        if (!"MEMBER".equals(session.getAttribute("loginRole")) || !(email instanceof String))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        return (String) email;
    }

    @GetMapping
    public List<Map<String,Object>> daftar(HttpSession session) {
        return jdbc.queryForList("""
            SELECT n.id_notifikasi, n.status, n.judul_buku, n.dibaca,
                   TO_CHAR(n.dibuat AT TIME ZONE 'Asia/Jakarta', 'DD Mon YYYY HH24:MI') AS tanggal
            FROM notifikasi n JOIN akun_pengguna a ON a.id_pengguna=n.id_pengguna
            WHERE a.email=? ORDER BY n.id_notifikasi DESC
            """, emailAnggota(session));
    }

    @PostMapping("/dibaca")
    public Map<String,Boolean> tandai(HttpSession session, @RequestParam long sampai) {
        jdbc.update("""
            UPDATE notifikasi n SET dibaca=TRUE FROM akun_pengguna a
            WHERE a.id_pengguna=n.id_pengguna AND a.email=? AND n.id_notifikasi<=? AND NOT n.dibaca
            """, emailAnggota(session), sampai);
        return Map.of("ok", true);
    }
}
