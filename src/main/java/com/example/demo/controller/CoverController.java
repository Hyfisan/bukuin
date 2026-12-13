package com.example.demo.controller;

import java.nio.file.*;
import java.io.IOException;
import java.util.UUID;
import org.springframework.core.io.Resource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class CoverController {
    // OOP: ENCAPSULATION - membatasi akses internal
    private final Path root = initRoot();

    private static Path initRoot() {
        String customDir = System.getenv("COVER_UPLOAD_DIR");
        Path dir = (customDir != null && !customDir.isBlank())
                ? Path.of(customDir)
                : Path.of(System.getProperty("user.home"), ".buku-in", "covers");
        return dir.toAbsolutePath().normalize();
    }

    public String save(MultipartFile file) throws IOException {
        if (file.getSize() > 5 * 1024 * 1024)
            throw new IllegalArgumentException("Cover maksimal 5 MB.");
        byte[] b = file.getBytes();
        String ext;
        if (b.length >= 8 && (b[0] & 255) == 137 && b[1] == 80 && b[2] == 78 && b[3] == 71 && b[4] == 13 && b[5] == 10
                && b[6] == 26 && b[7] == 10)
            ext = "png";
        else if (b.length >= 3 && (b[0] & 255) == 255 && (b[1] & 255) == 216 && (b[2] & 255) == 255)
            ext = "jpg";
        else if (b.length >= 12 && b[0] == 82 && b[1] == 73 && b[2] == 70 && b[3] == 70 && b[8] == 87 && b[9] == 69
                && b[10] == 66 && b[11] == 80)
            ext = "webp";
        else
            throw new IllegalArgumentException("Cover harus berupa gambar JPG, PNG atau WebP.");
        Files.createDirectories(root);
        String name = UUID.randomUUID() + "." + ext;
        Files.write(root.resolve(name), b, StandardOpenOption.CREATE_NEW);
        return "/covers/" + name;
    }

    @GetMapping("/covers/{name}")
    public ResponseEntity<Resource> read(@PathVariable String name) {
        if (!name.matches("[a-f0-9-]{36}\\.(jpg|png|webp)"))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        Path path = root.resolve(name);
        if (!Files.isRegularFile(path))
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        String type = name.endsWith(".jpg") ? "image/jpeg" : name.endsWith(".png") ? "image/png" : "image/webp";
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(type))
                .header("X-Content-Type-Options", "nosniff").body(new FileSystemResource(path));
    }
}
