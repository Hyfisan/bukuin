-- Jalankan satu kali pada database buku_in sebelum menggunakan menu Kelola Buku.
-- Kolom ini dipakai untuk menyimpan nomor panggil seperti pada formulir pustakawan.
ALTER TABLE buku ADD COLUMN IF NOT EXISTS nomor_panggil VARCHAR(60);
