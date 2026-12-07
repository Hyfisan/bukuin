package com.example.demo.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RoleController {
    // Mode demo: aplikasi saat ini memakai satu akun tetap.
    // OOP: ENCAPSULATION - membatasi akses internal
    private static final String EMAIL_USER = "nadia@email.com";
    // OOP: ENCAPSULATION - membatasi akses internal
    private final JdbcTemplate jdbcTemplate;

    public RoleController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping("/role/switch")
    public String switchRole(@RequestParam String role, RedirectAttributes redirect) {
        if (!"USER".equals(role) && !"ADMIN".equals(role)) {
            redirect.addFlashAttribute("error", "Pilihan role tidak valid.");
            return "redirect:/profil";
        }

        int updated = jdbcTemplate.update(
                "UPDATE akun_pengguna SET role = ? WHERE email = ?",
                role, EMAIL_USER);

        if (updated == 0) {
            redirect.addFlashAttribute("error", "Akun tidak ditemukan.");
            return "redirect:/profil";
        }
        return "ADMIN".equals(role) ? "redirect:/admin/peminjaman" : "redirect:/profil";
    }
}
