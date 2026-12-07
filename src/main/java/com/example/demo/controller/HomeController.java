package com.example.demo.controller;

import com.example.demo.repository.BukuRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    // OOP: ENCAPSULATION - membatasi akses internal
    private final BukuRepository bukuRepository;

    public HomeController(BukuRepository bukuRepository) {
        this.bukuRepository = bukuRepository;
    }

    @GetMapping("/")
    public String home(Model model, HttpSession session) {
        // OOP: ABSTRACTION - pemanggil tidak perlu mengetahui implementasi
        model.addAttribute("koleksiTerbaru", bukuRepository.findBukuTerbaru(5));
        model.addAttribute("loginRole", session.getAttribute("loginRole"));
        return "index";
    }
}
