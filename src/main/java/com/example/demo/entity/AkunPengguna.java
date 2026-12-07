
package com.example.demo.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "akun_pengguna")
public class AkunPengguna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pengguna")
    // OOP: ENCAPSULATION - membatasi akses internal
    private Long idPengguna;

    @Column(name = "nama_lengkap", length = 100, nullable = false)
    // OOP: ENCAPSULATION - membatasi akses internal
    private String namaLengkap;

    @Column(name = "email", length = 100, unique = true, nullable = false)
    // OOP: ENCAPSULATION - membatasi akses internal
    private String email;

    @Column(name = "password", length = 255, nullable = false)
    // OOP: ENCAPSULATION - membatasi akses internal
    private String password;

    @Column(name = "no_hp", length = 20)
    // OOP: ENCAPSULATION - membatasi akses internal
    private String noHp;

    @Column(name = "alamat", columnDefinition = "TEXT")
    // OOP: ENCAPSULATION - membatasi akses internal
    private String alamat;

    @Column(name = "role", length = 20, nullable = false)
    // OOP: ENCAPSULATION - membatasi akses internal
    private String role = "USER";

    @Column(name = "tanggal_daftar")
    // OOP: ENCAPSULATION - membatasi akses internal
    private LocalDateTime tanggalDaftar;

    // Getter dan Setter

    // OOP: ENCAPSULATION - akses atribut melalui method
    public Long getIdPengguna() {
        return idPengguna;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setIdPengguna(Long idPengguna) {
        this.idPengguna = idPengguna;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getNamaLengkap() {
        return namaLengkap;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getEmail() {
        return email;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setEmail(String email) {
        this.email = email;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getPassword() {
        return password;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setPassword(String password) {
        this.password = password;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getNoHp() {
        return noHp;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getAlamat() {
        return alamat;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setAlamat(String alamat) {
        this.alamat = alamat;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public String getRole() {
        return role;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setRole(String role) {
        this.role = role;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public LocalDateTime getTanggalDaftar() {
        return tanggalDaftar;
    }

    // OOP: ENCAPSULATION - akses atribut melalui method
    public void setTanggalDaftar(LocalDateTime tanggalDaftar) {
        this.tanggalDaftar = tanggalDaftar;
    }
}
