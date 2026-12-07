PENAMBAHAN 5 BUKU KATALOG BUKU-IN

1. Pastikan lima buku awal sudah ada pada tabel buku.
2. Buka database PostgreSQL yang dipakai aplikasi.
3. Jalankan file tambahan_5_buku.sql satu kali.
4. Jalankan ulang aplikasi lalu buka /katalog.

File SQL menggunakan kolom tabel buku yang sama dengan contoh: isbn, judul,
penulis, kategori, penerbit, tahun_terbit, cover_url, stok_total,
stok_tersedia, dan lokasi_rak.

Kelima data ini tetap berada di tabel buku agar detail buku dan proses
peminjaman memakai mekanisme yang sama dengan buku lainnya. Halaman Beranda
mengecualikan ISBN kelima buku ini sehingga penambahannya hanya terlihat
pada halaman Katalog.

PENTING: Jalankan SQL hanya satu kali. Jika file tambahan_5_buku.sql dari ZIP
versi sebelumnya sudah pernah dijalankan, periksa data lama terlebih dahulu
agar tidak ada tambahan buku lain yang membuat jumlah katalog lebih dari 10.
