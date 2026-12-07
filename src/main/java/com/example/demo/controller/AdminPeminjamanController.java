package com.example.demo.controller;

import com.example.demo.service.AdminPeminjamanService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminPeminjamanController {
    // OOP: ENCAPSULATION - membatasi akses internal
    private final AdminPeminjamanService service;

    public AdminPeminjamanController(AdminPeminjamanService service) {
        this.service = service;
    }

    // OOP: ENCAPSULATION - membatasi akses internal
    private void pastikanAdmin(HttpSession session) {
        if (!"LIBRARIAN".equals(session.getAttribute("loginRole"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Silakan masuk sebagai pustakawan terlebih dahulu.");
        }
    }

    @GetMapping("/peminjaman")
    public String halamanAdmin(Model model, HttpSession session) {
        pastikanAdmin(session);
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("daftarPengajuan", service.daftarMenunggu());
        return "admin/verifikasi-peminjaman";
    }

    @GetMapping("/peminjaman/{id}/detail")
    @ResponseBody
    public Object detail(@PathVariable long id, HttpSession session) {
        pastikanAdmin(session);
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        return service.detailPengajuan(id);
    }

    @PostMapping("/peminjaman/{id}/setujui")
    public String setujui(@PathVariable long id, RedirectAttributes redirect, HttpSession session) {
        pastikanAdmin(session);
        try {
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            service.setujui(id);
            redirect.addFlashAttribute("success", "Pengajuan berhasil disetujui dan stok buku diperbarui.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/peminjaman";
    }

    @PostMapping("/peminjaman/{id}/tolak")
    public String tolak(@PathVariable long id, RedirectAttributes redirect, HttpSession session) {
        pastikanAdmin(session);
        try {
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            service.tolak(id);
            redirect.addFlashAttribute("success", "Pengajuan berhasil ditolak.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/peminjaman";
    }

    @GetMapping("/kelola-peminjaman")
    public String kelola(Model model, HttpSession session) {
        pastikanAdmin(session);
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("transaksi", service.daftarTransaksi());
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("daftarPengajuan", service.daftarMenunggu());
        return "admin/kelola-peminjaman";
    }

    @PostMapping("/kelola-peminjaman/{id}/status")
    public String ubah(@PathVariable long id, @RequestParam String status, HttpSession session,
            RedirectAttributes redirect) {
        pastikanAdmin(session);
        try {
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            service.ubahStatus(id, status);
            redirect.addFlashAttribute("success", "Status peminjaman berhasil diperbarui.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/kelola-peminjaman";
    }
}
