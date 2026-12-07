
package com.example.demo.controller;

import com.example.demo.entity.Buku;
import com.example.demo.repository.BukuRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Map;

@Controller
public class BukuController {

    // OOP: ENCAPSULATION - membatasi akses internal
    private final BukuRepository bukuRepository;

    public BukuController(BukuRepository bukuRepository) {
        this.bukuRepository = bukuRepository;
    }

    @GetMapping("/informasi")
    public String informasi() {
        return "informasi";
    }

    @GetMapping("/katalog")
    public String katalog(
            @RequestParam(required = false, defaultValue = "semua") String kategori,
            @RequestParam(required = false, defaultValue = "semua") String ketersediaan,
            Model model) {
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("daftarBuku", bukuRepository.findKatalog(kategori, ketersediaan));
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("daftarKategori", bukuRepository.findSemuaKategori());
        model.addAttribute("kategoriTerpilih", kategori);
        model.addAttribute("ketersediaanTerpilih", ketersediaan);
        return "katalog";
    }

    @GetMapping("/buku/{id}")
    public String detailBuku(
            @PathVariable Long id,
            Model model) {

        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        Map<String, Object> buku = bukuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Buku tidak ditemukan"));

        model.addAttribute("buku", buku);

        return "buku-detail";
    }
}
