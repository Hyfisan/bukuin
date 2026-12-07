BEGIN;
CREATE TABLE IF NOT EXISTS notifikasi (
 id_notifikasi BIGSERIAL PRIMARY KEY,
 id_pengguna BIGINT NOT NULL REFERENCES akun_pengguna(id_pengguna) ON DELETE CASCADE,
 status VARCHAR(20) NOT NULL,
 judul_buku VARCHAR(150) NOT NULL,
 dibuat TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 dibaca BOOLEAN NOT NULL DEFAULT FALSE
);
CREATE INDEX IF NOT EXISTS idx_notifikasi_pengguna ON notifikasi(id_pengguna, id_notifikasi DESC);
CREATE OR REPLACE FUNCTION catat_notifikasi_peminjaman() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
 IF TG_OP = 'UPDATE' THEN
   IF NEW.status IS NOT DISTINCT FROM OLD.status THEN RETURN NEW; END IF;
 END IF;
 IF NEW.status IN ('DISETUJUI','DITOLAK','DIPINJAM','MENUNGGU_KEMBALI','DIKEMBALIKAN') THEN
   INSERT INTO notifikasi(id_pengguna,status,judul_buku)
   SELECT NEW.id_pengguna,NEW.status,b.judul FROM buku b WHERE b.id_buku=NEW.id_buku;
 END IF;
 RETURN NEW;
END;
$$;
DROP TRIGGER IF EXISTS trg_notifikasi_peminjaman ON riwayat_peminjaman;
CREATE TRIGGER trg_notifikasi_peminjaman AFTER INSERT OR UPDATE OF status ON riwayat_peminjaman
FOR EACH ROW EXECUTE FUNCTION catat_notifikasi_peminjaman();
COMMIT;
