
package com.example.demo.repository;

import com.example.demo.entity.AkunPengguna;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
// AkunPenggunaRepository mewarisi method dari interface JpaRepository, sehingga
// dapat menggunakan method bawaan seperti: save(),findById(),dll
// abstraksi, Detail implementasi untuk mengakses database ditangani oleh Spring
// Data JPA
// OOP: ABSTRACTION - kontrak interface
public interface AkunPenggunaRepository
        // OOP: INHERITANCE - pewarisan interface Spring Data
        extends JpaRepository<AkunPengguna, Long> {

    // Mencari akun berdasarkan email
    Optional<AkunPengguna> findByEmail(String email);

    // Memeriksa apakah email sudah digunakan
    boolean existsByEmail(String email);

}
