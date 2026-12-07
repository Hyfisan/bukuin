
package com.example.demo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "buku")
public class Buku {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_buku")
    // OOP: ENCAPSULATION - membatasi akses internal
    private Long idBuku;

    // OOP: ENCAPSULATION - membatasi akses internal
    private String isbn;

    // OOP: ENCAPSULATION - membatasi akses internal
    private String judul;

    // OOP: ENCAPSULATION - membatasi akses internal
    private String penulis;

    // OOP: ENCAPSULATION - membatasi akses internal
    private String kategori;

    // OOP: ENCAPSULATION - membatasi akses internal
    private String penerbit;

    @Column(name = "tahun_terbit")
    // OOP: ENCAPSULATION - membatasi akses internal
    private Integer tahunTerbit;

    // OOP: ENCAPSULATION - membatasi akses internal
    private String deskripsi;

    @Column(name = "cover_url")
    // OOP: ENCAPSULATION - membatasi akses internal
    private String coverUrl;

    @Column(name = "stok_total")
    // OOP: ENCAPSULATION - membatasi akses internal
    private Integer stokTotal;

    @Column(name = "stok_tersedia")
    // OOP: ENCAPSULATION - membatasi akses internal
    private Integer stokTersedia;

    @Column(name = "lokasi_rak")
    // OOP: ENCAPSULATION - membatasi akses internal
    private String lokasiRak;

    // Getter dan Setter

    // OOP: ENCAPSULATION - akses atribut melalui method
    public Long getIdBuku() {
        return idBuku;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setIdBuku(Long idBuku) {
        this.idBuku = idBuku;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getIsbn() {
        return isbn;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getJudul() {
        return judul;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setJudul(String judul) {
        this.judul = judul;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getPenulis() {
        return penulis;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setPenulis(String penulis) {
        this.penulis = penulis;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getKategori() {
        return kategori;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getPenerbit() {
        return penerbit;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setPenerbit(String penerbit) {
        this.penerbit = penerbit;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public Integer getTahunTerbit() {
        return tahunTerbit;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setTahunTerbit(Integer tahunTerbit) {
        this.tahunTerbit = tahunTerbit;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getDeskripsi() {
        return deskripsi;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getCoverUrl() {
        return coverUrl;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public Integer getStokTotal() {
        return stokTotal;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setStokTotal(Integer stokTotal) {
        this.stokTotal = stokTotal;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public Integer getStokTersedia() {
        return stokTersedia;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setStokTersedia(Integer stokTersedia) {
        this.stokTersedia = stokTersedia;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getLokasiRak() {
        return lokasiRak;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setLokasiRak(String lokasiRak) {
        this.lokasiRak = lokasiRak;
    }
}
