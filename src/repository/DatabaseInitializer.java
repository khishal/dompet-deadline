
package repository;

import database.Database;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.SQLException;

public class DatabaseInitializer {

    public static void initialize() {

        String kategori = """
            CREATE TABLE IF NOT EXISTS kategori (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nama TEXT NOT NULL,
                jenis TEXT NOT NULL
                    CHECK (jenis IN ('PEMASUKAN', 'PENGELUARAN'))
            )
            """;

        String tugas = """
            CREATE TABLE IF NOT EXISTS tugas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                judul TEXT NOT NULL,
                mata_kuliah TEXT NOT NULL,
                tenggat TEXT NOT NULL,
                prioritas TEXT NOT NULL
                    CHECK (prioritas IN ('TINGGI', 'SEDANG', 'RENDAH')),
                selesai INTEGER NOT NULL DEFAULT 0
                    CHECK (selesai IN (0, 1))
            )
            """;

        String transaksi = """
            CREATE TABLE IF NOT EXISTS transaksi (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                tanggal TEXT NOT NULL,
                jumlah INTEGER NOT NULL CHECK (jumlah > 0),
                kategori_id INTEGER NOT NULL,
                tugas_id INTEGER,
                catatan TEXT,

                FOREIGN KEY (kategori_id)
                    REFERENCES kategori(id),

                FOREIGN KEY (tugas_id)
                    REFERENCES tugas(id)
                    ON DELETE SET NULL
            )
            """;

        try (Connection conn = Database.connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(kategori);
            stmt.execute(tugas);
            stmt.execute(transaksi);

            String kategoriDefault = """
                INSERT INTO kategori (nama, jenis)
                SELECT 'Gaji', 'PEMASUKAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Gaji' AND jenis = 'PEMASUKAN'
                );

                INSERT INTO kategori (nama, jenis)
                SELECT 'Uang Saku', 'PEMASUKAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Uang Saku' AND jenis = 'PEMASUKAN'
                );

                INSERT INTO kategori (nama, jenis)
                SELECT 'Beasiswa', 'PEMASUKAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Beasiswa' AND jenis = 'PEMASUKAN'
                );

                INSERT INTO kategori (nama, jenis)
                SELECT 'Makanan', 'PENGELUARAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Makanan' AND jenis = 'PENGELUARAN'
                );

                INSERT INTO kategori (nama, jenis)
                SELECT 'Transportasi', 'PENGELUARAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Transportasi' AND jenis = 'PENGELUARAN'
                );

                INSERT INTO kategori (nama, jenis)
                SELECT 'Pendidikan', 'PENGELUARAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Pendidikan' AND jenis = 'PENGELUARAN'
                );

                INSERT INTO kategori (nama, jenis)
                SELECT 'Hiburan', 'PENGELUARAN'
                WHERE NOT EXISTS (
                    SELECT 1 FROM kategori
                    WHERE nama = 'Hiburan' AND jenis = 'PENGELUARAN'
                );
                """;

            for (String sql : kategoriDefault.split(";")) {
                if (!sql.trim().isEmpty()) {
                    stmt.execute(sql);
                }
            }

            System.out.println("Semua tabel berhasil dibuat!");

        } catch (SQLException e) {
            System.out.println("Gagal membuat tabel: " + e.getMessage());
        }
    }
}
