package com.example.demo.controller;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class LoginController {

    // Akun demonstrasi sementara sesuai desain login.
    // OOP: ENCAPSULATION - membatasi akses internal
    private static final String MEMBER_ID = "AGT-0001";
    // OOP: ENCAPSULATION - membatasi akses internal
    private static final String MEMBER_PASSWORD = "member123";
    // OOP: ENCAPSULATION - membatasi akses internal
    private static final String LIBRARIAN_ID = "PST-001";
    // OOP: ENCAPSULATION - membatasi akses internal
    private static final String LIBRARIAN_PASSWORD = "pustakawan123";

    @GetMapping("/login")
    public String login(HttpSession session) {
        if ("LIBRARIAN".equals(session.getAttribute("loginRole"))) {
            return "redirect:/admin/peminjaman";
        }
        if ("MEMBER".equals(session.getAttribute("loginRole"))) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String prosesLogin(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirect) {

        if (MEMBER_ID.equalsIgnoreCase(username.trim())
                && MEMBER_PASSWORD.equals(password)) {
            session.setAttribute("loginRole", "MEMBER");
            session.setAttribute("loginUsername", MEMBER_ID);
            session.setAttribute("loginDisplayName", "Rina Maharani");
            // Akun anggota yang dipakai halaman profil pada data proyek saat ini.
            session.setAttribute("loginEmail", "nadia@email.com");
            String tujuan = (String) session.getAttribute("afterLoginRedirect");
            session.removeAttribute("afterLoginRedirect");
            if (tujuan != null && tujuan.startsWith("/") && !tujuan.startsWith("//")) {
                return "redirect:" + tujuan;
            }
            return "redirect:/";
        }

        if (LIBRARIAN_ID.equalsIgnoreCase(username.trim())
                && LIBRARIAN_PASSWORD.equals(password)) {
            session.setAttribute("loginRole", "LIBRARIAN");
            session.setAttribute("loginUsername", LIBRARIAN_ID);
            session.setAttribute("loginDisplayName", "Sari Anggraini");
            return "redirect:/admin/peminjaman";
        }

        redirect.addFlashAttribute("error", "ID pengguna atau kata sandi tidak sesuai.");
        return "redirect:/login";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
