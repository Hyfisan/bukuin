-- Jalankan satu kali pada database BUKU-IN setelah lima buku awal tersedia.
-- Lima buku tambahan ini disimpan pada tabel buku sehingga dapat dibuka melalui
-- detail buku dan dipilih pada alur peminjaman seperti koleksi lainnya.
-- Katalog membaca seluruh data dari tabel buku; halaman Beranda mengecualikan
-- ISBN di bawah agar kelima buku ini hanya muncul pada halaman Katalog.

INSERT INTO buku
(isbn, judul, penulis, kategori, penerbit,
 tahun_terbit, cover_url, stok_total,
 stok_tersedia, lokasi_rak)
VALUES
('9786020333175', 'Perahu Kertas',
 'Dee Lestari', 'Fiksi', 'Bentang Pustaka',
 2009, 'https://placehold.co/300x450?text=Perahu+Kertas',
 3, 3, 'A-02'),

('9786020324784', 'Hujan',
 'Tere Liye', 'Fiksi', 'Gramedia Pustaka Utama',
 2016, 'https://placehold.co/300x450?text=Hujan',
 3, 3, 'A-03'),

('9780857197689', 'The Psychology of Money',
 'Morgan Housel', 'Keuangan', 'Harriman House',
 2020, 'https://placehold.co/300x450?text=Psychology+of+Money',
 2, 2, 'E-01'),

('9781455586691', 'Deep Work',
 'Cal Newport', 'Pengembangan Diri', 'Grand Central Publishing',
 2016, 'https://placehold.co/300x450?text=Deep+Work',
 2, 2, 'D-03'),

('9780062316097', 'Sapiens: A Brief History of Humankind',
 'Yuval Noah Harari', 'Sejarah', 'Harper',
 2015, 'https://placehold.co/300x450?text=Sapiens',
 2, 2, 'S-01');
