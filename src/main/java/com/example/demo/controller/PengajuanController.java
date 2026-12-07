package com.example.demo.controller;

import com.example.demo.service.PengajuanService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.List;

@Controller
public class PengajuanController {

    // OOP: ENCAPSULATION - membatasi akses internal
    private final PengajuanService service;

    // Gunakan akun user yang sudah tersedia di database
    // OOP: ENCAPSULATION - membatasi akses internal
    private static final String EMAIL_USER = "nadia@email.com";

    public PengajuanController(PengajuanService service) {
        this.service = service;
    }

    // Memulai pengajuan dari detail buku
    @GetMapping("/peminjaman/ajukan/{idBuku}")
    public String mulaiPengajuan(
            @PathVariable Long idBuku,
            RedirectAttributes redirect,
            HttpSession session) {

        String akses = wajibLogin(session, "/peminjaman/ajukan/" + idBuku);
        if (akses != null) return akses;

        redirect.addAttribute("ids", idBuku);
        return "redirect:/pengajuan";
    }

    // Menampilkan halaman pengajuan
    @GetMapping("/pengajuan")
    public String halamanPengajuan(
            @RequestParam(required = false) List<Long> ids,
            Model model,
            HttpSession session) {

        String akses = wajibLogin(session, buatTargetPengajuan(ids));
        if (akses != null) return akses;

        List<Long> pilihan = ids == null
                // OOP: POLYMORPHISM - tipe interface dengan implementasi konkret
                ? new ArrayList<>()
                : ids.stream().distinct().toList();

        model.addAttribute(
                "bukuPilihan",
                // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
                service.getBukuPilihan(pilihan));

        model.addAttribute(
                "ringkasan",
                // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
                service.getRingkasan(EMAIL_USER));

        return "pengajuan/ajukan-peminjaman";
    }

    // Mengirim pengajuan
    @PostMapping("/pengajuan/kirim")
    public String kirimPengajuan(
            @RequestParam(required = false) List<Long> ids,
            RedirectAttributes redirect,
            HttpSession session) {

        String akses = wajibLogin(session, buatTargetPengajuan(ids));
        if (akses != null) return akses;

        try {
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            service.kirimPengajuan(EMAIL_USER, ids);

            redirect.addFlashAttribute(
                    "success",
                    "Pengajuan peminjaman berhasil dikirim.");

            return "redirect:/pengajuan/berhasil";

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute("error", e.getMessage());

            if (ids != null) {
                redirect.addAttribute("ids", ids);
            }

            return "redirect:/pengajuan";
        }
    }

    // Menyediakan daftar buku untuk popup
    @GetMapping("/api/buku/tersedia")
    @ResponseBody
    public List<java.util.Map<String, Object>> daftarBukuTersedia(HttpSession session) {
        if (!"MEMBER".equals(session.getAttribute("loginRole"))) {
            return List.of();
        }
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        return service.getBukuTersedia();
    }

    // Halaman berhasil hanya dapat dibuka oleh anggota yang sudah login.
    @GetMapping("/pengajuan/berhasil")
    public String berhasil(HttpSession session) {
        String akses = wajibLogin(session, "/pengajuan/berhasil");
        if (akses != null) return akses;
        return "pengajuan/berhasil";
    }

    // Memastikan seluruh alur pengajuan hanya dapat digunakan anggota yang login.
    private String wajibLogin(HttpSession session, String tujuanSetelahLogin) {
        if (!"MEMBER".equals(session.getAttribute("loginRole"))) {
            session.setAttribute("afterLoginRedirect", tujuanSetelahLogin);
            return "redirect:/login";
        }
        return null;
    }

    // Menjaga buku yang dipilih ketika pengguna diarahkan ke halaman login.
    private String buatTargetPengajuan(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return "/pengajuan";
        StringBuilder target = new StringBuilder("/pengajuan?");
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0) target.append("&");
            target.append("ids=").append(ids.get(i));
        }
        return target.toString();
    }
}
