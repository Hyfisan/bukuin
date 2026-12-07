package com.example.demo.controller;

import com.example.demo.repository.BukuRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.*;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class AdminPlaceholderController {
    // OOP: ENCAPSULATION - membatasi akses internal
    private final BukuRepository bukuRepository;
    // OOP: ENCAPSULATION - membatasi akses internal
    private final CoverController covers = new CoverController();

    public AdminPlaceholderController(BukuRepository bukuRepository) {
        this.bukuRepository = bukuRepository;
    }

    // OOP: ENCAPSULATION - membatasi akses internal
    private void pastikanPustakawan(HttpSession session) {
        if (!"LIBRARIAN".equals(session.getAttribute("loginRole")))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Silakan masuk sebagai pustakawan terlebih dahulu.");
    }

    @GetMapping("/admin/buku")
    public String kelolaBuku(@RequestParam(defaultValue = "semua") String kategori,
            @RequestParam(defaultValue = "semua") String ketersediaan, Model model, HttpSession session) {
        pastikanPustakawan(session);
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("daftarBuku", bukuRepository.findSemuaBukuAdmin(kategori, ketersediaan));
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("daftarKategori", bukuRepository.findSemuaKategori());
        model.addAttribute("kategoriTerpilih", kategori);
        model.addAttribute("ketersediaanTerpilih", ketersediaan);
        model.addAttribute("menuAktif", "buku");
        model.addAttribute("judulHalaman", "Manajemen Buku");
        return "admin/kelola-buku";
    }

    @PostMapping("/admin/buku/tambah")
    public String tambahBuku(@RequestParam Map<String, String> form,
            @RequestParam(value = "cover_file", required = false) MultipartFile cover, RedirectAttributes redirect,
            HttpSession session) {
        pastikanPustakawan(session);
        try {
            Map<String, Object> b = validasi(form);
            if (cover != null && !cover.isEmpty())
                b.put("cover_url", covers.save(cover));
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            bukuRepository.tambahBuku(b);
            redirect.addFlashAttribute("success", "Buku berhasil ditambahkan.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", pesan(e, "Buku gagal ditambahkan. Periksa kembali datanya."));
        }
        return "redirect:/admin/buku";
    }

    @PostMapping("/admin/buku/{id}/edit")
    public String editBuku(@PathVariable long id, @RequestParam Map<String, String> form,
            @RequestParam(value = "cover_file", required = false) MultipartFile cover, RedirectAttributes redirect,
            HttpSession session) {
        pastikanPustakawan(session);
        try {
            Map<String, Object> b = validasi(form);
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            Map<String, Object> lama = bukuRepository.findById(id).orElseThrow();
            b.put("cover_url", cover != null && !cover.isEmpty() ? covers.save(cover) : lama.get("cover_url"));
            int dipinjam = angka(lama.get("stok_total")) - angka(lama.get("stok_tersedia"));
            int tersedia = angka(b.get("stok_tersedia"));
            if (tersedia < 0)
                throw new IllegalArgumentException("Stok tersedia tidak boleh negatif.");
            b.put("stok_total", tersedia + Math.max(0, dipinjam));
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            bukuRepository.ubahBuku(id, b);
            redirect.addFlashAttribute("success", "Informasi buku berhasil diperbarui.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", pesan(e, "Perubahan buku gagal disimpan."));
        }
        return "redirect:/admin/buku";
    }

    @PostMapping("/admin/buku/{id}/hapus")
    public String hapusBuku(@PathVariable long id, RedirectAttributes redirect, HttpSession session) {
        pastikanPustakawan(session);
        try {
            // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
            bukuRepository.hapusBuku(id);
            redirect.addFlashAttribute("success", "Buku berhasil dihapus.");
        } catch (DataIntegrityViolationException e) {
            redirect.addFlashAttribute("error",
                    "Buku tidak dapat dihapus karena sudah tercatat dalam pengajuan atau riwayat peminjaman.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Buku gagal dihapus.");
        }
        return "redirect:/admin/buku";
    }

    // OOP: ENCAPSULATION - membatasi akses internal
    private Map<String, Object> validasi(Map<String, String> f) {
        String[] wajib = { "judul", "penulis", "isbn", "kategori", "tahun_terbit", "stok_tersedia" };
        for (String k : wajib)
            if (f.get(k) == null || f.get(k).isBlank())
                throw new IllegalArgumentException("Kolom wajib harus diisi.");
        int tahun = Integer.parseInt(f.get("tahun_terbit"));
        int stok = Integer.parseInt(f.get("stok_tersedia"));
        if (tahun < 1 || stok < 0)
            throw new IllegalArgumentException("Tahun dan stok harus bernilai valid.");
        // OOP: POLYMORPHISM - tipe interface dengan implementasi konkret
        Map<String, Object> b = new HashMap<>();
        for (String k : List.of("judul", "penulis", "isbn", "kategori", "penerbit", "nomor_panggil", "cover_url",
                "lokasi_rak"))
            b.put(k, blankNull(f.get(k)));
        b.put("tahun_terbit", tahun);
        b.put("stok_tersedia", stok);
        return b;
    }

    // OOP: ENCAPSULATION - membatasi akses internal
    private String blankNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    // OOP: ENCAPSULATION - membatasi akses internal
    private int angka(Object o) {
        return o == null ? 0 : ((Number) o).intValue();
    }

    // OOP: ENCAPSULATION - membatasi akses internal
    private String pesan(Exception e, String fallback) {
        return e instanceof IllegalArgumentException && e.getMessage() != null ? e.getMessage() : fallback;
    }
}
