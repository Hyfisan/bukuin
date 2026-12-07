BEGIN;
ALTER TABLE riwayat_peminjaman ADD COLUMN IF NOT EXISTS id_transaksi_kelola BIGSERIAL;
CREATE UNIQUE INDEX IF NOT EXISTS idx_transaksi_kelola ON riwayat_peminjaman(id_transaksi_kelola);
ALTER TABLE riwayat_peminjaman ALTER COLUMN tanggal_pinjam DROP NOT NULL, ALTER COLUMN tanggal_jatuh_tempo DROP NOT NULL;
-- Replace existing status-only CHECK constraints while preserving other checks.
DO $$ DECLARE c record; BEGIN
 FOR c IN SELECT conname FROM pg_constraint WHERE conrelid='riwayat_peminjaman'::regclass AND contype='c' AND conkey=ARRAY[(SELECT attnum FROM pg_attribute WHERE attrelid='riwayat_peminjaman'::regclass AND attname='status')]::smallint[] LOOP
 EXECUTE format('ALTER TABLE riwayat_peminjaman DROP CONSTRAINT %I',c.conname);
 END LOOP;
END $$;
ALTER TABLE riwayat_peminjaman ALTER COLUMN status TYPE VARCHAR(32) USING status::text;
ALTER TABLE riwayat_peminjaman ADD CONSTRAINT cek_status_riwayat_kelola CHECK (status IN ('MENUNGGU','DISETUJUI','DIPINJAM','MENUNGGU_KEMBALI','DIKEMBALIKAN','DITOLAK')) NOT VALID;
COMMIT;
