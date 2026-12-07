1. Backup database PostgreSQL buku_in.
2. Jalankan update_kelola_peminjaman.sql melalui Query Tool pgAdmin pada database buku_in sebelum menjalankan aplikasi. Migrasi menambahkan ID transaksi unik dan status MENUNGGU_KEMBALI. Skema asli riwayat tidak disertakan pada ZIP, sehingga periksa constraint/tipe status khusus bila migrasi gagal.
3. Jalankan aplikasi seperti sebelumnya (mvnw.cmd spring-boot:run pada Windows).
4. Login pustakawan, buka Kelola Peminjaman. Uji Batal, Catat sebagai dipinjam, Tandai menunggu pengembalian, dan Validasi pengembalian. Muat ulang profil anggota setelah tiap aksi; pengembalian harus muncul di riwayat dan stok bertambah satu kali.
Tanggal pinjam dan jatuh tempo (7 hari) ditetapkan ketika buku dicatat dipinjam. Stok tetap dikurangi saat persetujuan seperti versi awal.
Belum diuji dengan database asli atau build Maven di lingkungan pembuat ZIP.
