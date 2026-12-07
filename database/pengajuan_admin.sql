-- Jalankan hanya jika tabel pengajuan_peminjaman dan detail_pengajuan belum ada.
-- Pastikan tabel akun_pengguna, buku, dan riwayat_peminjaman sudah dibuat.

CREATE TABLE IF NOT EXISTS pengajuan_peminjaman (
    id_pengajuan BIGSERIAL PRIMARY KEY,
    id_pengguna BIGINT NOT NULL REFERENCES akun_pengguna(id_pengguna),
    tanggal_pengajuan TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status VARCHAR(20) NOT NULL DEFAULT 'MENUNGGU',
    CONSTRAINT cek_status_pengajuan
      CHECK (status IN ('MENUNGGU', 'DISETUJUI', 'DITOLAK'))
);

CREATE TABLE IF NOT EXISTS detail_pengajuan (
    id_detail BIGSERIAL PRIMARY KEY,
    id_pengajuan BIGINT NOT NULL REFERENCES pengajuan_peminjaman(id_pengajuan) ON DELETE CASCADE,
    id_buku BIGINT NOT NULL REFERENCES buku(id_buku),
    CONSTRAINT unik_buku_per_pengajuan UNIQUE (id_pengajuan, id_buku)
);

CREATE INDEX IF NOT EXISTS idx_pengajuan_status ON pengajuan_peminjaman(status);
CREATE INDEX IF NOT EXISTS idx_pengajuan_pengguna ON pengajuan_peminjaman(id_pengguna);
CREATE INDEX IF NOT EXISTS idx_detail_pengajuan_id ON detail_pengajuan(id_pengajuan);

-- Ganti email jika akun tetap yang digunakan aplikasi berbeda.
-- Untuk demo pergantian role, akun yang sedang dipakai bisa diubah dari menu profil.
