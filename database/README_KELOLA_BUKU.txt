FITUR KELOLA BUKU - BUKU-IN

1. Buka database buku_in di PostgreSQL.
2. Jalankan file update_kelola_buku.sql satu kali. Script hanya menambahkan kolom nomor_panggil jika belum ada dan tidak menghapus data.
3. Jalankan ulang aplikasi Spring Boot dan login menggunakan akun pustakawan.
4. Buka menu Kelola Buku.

Fitur:
- Menampilkan semua buku (stok tersedia maupun habis).
- Filter kategori dan ketersediaan; tidak ada kolom pencarian.
- Tambah buku melalui popup formulir.
- Edit informasi buku melalui popup formulir yang sama.
- Hapus buku dengan konfirmasi.

Catatan stok saat edit:
Stok yang sedang dipinjam tetap dihitung. Ketika stok tersedia diubah, sistem menyesuaikan stok total dengan mempertahankan jumlah eksemplar yang sedang dipinjam.
Buku yang sudah terhubung ke data pengajuan/riwayat mungkin tidak dapat dihapus karena foreign key database; sistem akan menampilkan pesan dan menjaga riwayat tetap utuh.
