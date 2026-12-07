package com.example.demo.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public class BukuRepository {
    // OOP: ENCAPSULATION - membatasi akses internal
    private final JdbcTemplate jdbcTemplate;
    public BukuRepository(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public List<Map<String,Object>> findBukuTersedia() {
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        return jdbcTemplate.queryForList("SELECT id_buku, judul, penulis, kategori, cover_url, stok_tersedia FROM buku WHERE stok_tersedia > 0 ORDER BY judul ASC");
    }
    public List<Map<String,Object>> findBukuByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) return List.of();
        String marks = String.join(",", Collections.nCopies(ids.size(), "?"));
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        return jdbcTemplate.queryForList("SELECT id_buku, judul, penulis, kategori, cover_url, stok_tersedia FROM buku WHERE id_buku IN ("+marks+") AND stok_tersedia > 0", ids.toArray());
    }
    public Optional<Map<String,Object>> findById(Long id) {
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        List<Map<String,Object>> rows = jdbcTemplate.queryForList("SELECT * FROM buku WHERE id_buku = ?", id);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }
    public List<Map<String,Object>> findKatalog(String kategori, String ketersediaan) {
        // OOP: POLYMORPHISM - tipe interface dengan implementasi konkret
        StringBuilder sql = new StringBuilder("SELECT * FROM buku WHERE 1=1"); List<Object> args = new ArrayList<>();
        if (kategori != null && !kategori.isBlank() && !kategori.equalsIgnoreCase("semua")) { sql.append(" AND LOWER(TRIM(kategori))=LOWER(TRIM(?))"); args.add(kategori); }
        if ("tersedia".equalsIgnoreCase(ketersediaan)) sql.append(" AND stok_tersedia > 0");
        else if ("habis".equalsIgnoreCase(ketersediaan)) sql.append(" AND COALESCE(stok_tersedia,0) <= 0");
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        sql.append(" ORDER BY id_buku DESC"); return jdbcTemplate.queryForList(sql.toString(), args.toArray());
    }
    public List<String> findSemuaKategori() {
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        return jdbcTemplate.queryForList("SELECT DISTINCT kategori FROM buku WHERE kategori IS NOT NULL AND TRIM(kategori) <> '' ORDER BY kategori", String.class);
    }
    public List<Map<String,Object>> findSemuaBukuAdmin(String kategori, String ketersediaan) {
        // OOP: POLYMORPHISM - tipe interface dengan implementasi konkret
        StringBuilder sql = new StringBuilder("SELECT * FROM buku WHERE 1=1"); List<Object> args = new ArrayList<>();
        if (kategori != null && !kategori.isBlank() && !kategori.equalsIgnoreCase("semua")) { sql.append(" AND LOWER(TRIM(kategori))=LOWER(TRIM(?))"); args.add(kategori); }
        if ("tersedia".equalsIgnoreCase(ketersediaan)) sql.append(" AND stok_tersedia > 0");
        else if ("habis".equalsIgnoreCase(ketersediaan)) sql.append(" AND COALESCE(stok_tersedia,0) <= 0");
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        sql.append(" ORDER BY judul ASC"); return jdbcTemplate.queryForList(sql.toString(), args.toArray());
    }
    public List<Map<String,Object>> findBukuTerbaru(int limit) {
        // OOP: POLYMORPHISM - penggunaan overload JdbcTemplate
        return jdbcTemplate.queryForList("SELECT * FROM buku WHERE isbn NOT IN ('9786020333175','9786020324784','9780857197689','9781455586691','9780062316097') ORDER BY id_buku DESC LIMIT ?", limit);
    }
    public void tambahBuku(Map<String,Object> b) {
        jdbcTemplate.update("INSERT INTO buku (isbn,judul,penulis,kategori,penerbit,tahun_terbit,nomor_panggil,cover_url,stok_total,stok_tersedia,lokasi_rak) VALUES (?,?,?,?,?,?,?,?,?,?,?)",
            b.get("isbn"),b.get("judul"),b.get("penulis"),b.get("kategori"),b.get("penerbit"),b.get("tahun_terbit"),b.get("nomor_panggil"),b.get("cover_url"),b.get("stok_tersedia"),b.get("stok_tersedia"),b.get("lokasi_rak"));
    }
    public void ubahBuku(long id, Map<String,Object> b) {
        jdbcTemplate.update("UPDATE buku SET isbn=?,judul=?,penulis=?,kategori=?,penerbit=?,tahun_terbit=?,nomor_panggil=?,cover_url=?,stok_total=?,stok_tersedia=?,lokasi_rak=? WHERE id_buku=?",
            b.get("isbn"),b.get("judul"),b.get("penulis"),b.get("kategori"),b.get("penerbit"),b.get("tahun_terbit"),b.get("nomor_panggil"),b.get("cover_url"),b.get("stok_total"),b.get("stok_tersedia"),b.get("lokasi_rak"),id);
    }
    public void hapusBuku(long id) { jdbcTemplate.update("DELETE FROM buku WHERE id_buku=?", id); }
}
