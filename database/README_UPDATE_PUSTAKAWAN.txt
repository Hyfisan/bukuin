UPDATE PANEL PUSTAKAWAN BUKU-IN

Perubahan pada versi ini:
1. Tombol profil di header panel pustakawan dapat dibuka dan menampilkan opsi Keluar.
2. Tombol Keluar mengirim POST /logout, menghapus session, lalu mengarahkan pengguna ke /login.
3. Sidebar panel pustakawan hanya menampilkan tiga menu: Kelola Buku, Verifikasi Pengajuan, dan Kelola Peminjaman.
4. Halaman verifikasi pengajuan yang sudah ada tetap digunakan, termasuk detail, setujui, dan tolak.
5. Route /admin/buku dan /admin/kelola-peminjaman saat ini menampilkan pemberitahuan bahwa halaman fiturnya belum tersedia. Menu tersebut belum merupakan fitur CRUD/pengelolaan yang berfungsi.

Akun demo pustakawan:
ID: PST-001
Password: pustakawan123

Tidak ada perubahan skema database dan tidak ada SQL tambahan yang perlu dijalankan untuk update ini.
