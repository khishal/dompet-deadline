
package repository;

import database.Database;
import model.Transaksi;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TransaksiRepository {

    public static class RingkasanKeuangan {
        private final long saldoBulanIni;
        private final long totalPengeluaran;
        private final long biayaTugasAktif;

        public RingkasanKeuangan(
            long saldoBulanIni,
            long totalPengeluaran,
            long biayaTugasAktif
        ) {
            this.saldoBulanIni = saldoBulanIni;
            this.totalPengeluaran = totalPengeluaran;
            this.biayaTugasAktif = biayaTugasAktif;
        }

        public long getSaldoBulanIni() {
            return saldoBulanIni;
        }

        public long getTotalPengeluaran() {
            return totalPengeluaran;
        }

        public long getBiayaTugasAktif() {
            return biayaTugasAktif;
        }
    }

    public RingkasanKeuangan ambilRingkasanKeuangan(
        LocalDate tanggal
    ) throws SQLException {
        String sql = """
            SELECT
                COALESCE(SUM(
                    CASE
                        WHEN t.tanggal >= ? AND t.tanggal < ? THEN
                            CASE
                                WHEN k.jenis = 'PEMASUKAN' THEN t.jumlah
                                WHEN k.jenis = 'PENGELUARAN' THEN -t.jumlah
                                ELSE 0
                            END
                        ELSE 0
                    END
                ), 0) AS saldo_bulan_ini,
                COALESCE(SUM(
                    CASE
                        WHEN k.jenis = 'PENGELUARAN' THEN t.jumlah
                        ELSE 0
                    END
                ), 0) AS total_pengeluaran,
                COALESCE(SUM(
                    CASE
                        WHEN k.jenis = 'PENGELUARAN'
                            AND tg.id IS NOT NULL
                            AND tg.selesai = 0
                        THEN t.jumlah
                        ELSE 0
                    END
                ), 0) AS biaya_tugas_aktif
            FROM transaksi t
            JOIN kategori k ON k.id = t.kategori_id
            LEFT JOIN tugas tg ON tg.id = t.tugas_id
            """;

        LocalDate awalBulan = tanggal.withDayOfMonth(1);
        LocalDate awalBulanBerikutnya = awalBulan.plusMonths(1);

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, awalBulan.toString());
            pstmt.setString(2, awalBulanBerikutnya.toString());

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new RingkasanKeuangan(
                        rs.getLong("saldo_bulan_ini"),
                        rs.getLong("total_pengeluaran"),
                        rs.getLong("biaya_tugas_aktif")
                    );
                }
            }
        }

        throw new SQLException("Ringkasan keuangan tidak dapat dibaca.");
    }

    // CREATE: Menambahkan transaksi
    public void tambah(Transaksi transaksi) throws SQLException {

        String sql = """
            INSERT INTO transaksi
            (tanggal, jumlah, kategori_id, tugas_id, catatan)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, transaksi.getTanggal().toString());
            pstmt.setLong(2, transaksi.getJumlah());
            pstmt.setInt(3, transaksi.getKategoriId());

            if (transaksi.getTugasId() == null) {
                pstmt.setNull(4, Types.INTEGER);
            } else {
                pstmt.setInt(4, transaksi.getTugasId());
            }

            pstmt.setString(5, transaksi.getCatatan());

            pstmt.executeUpdate();
        }
    }

    // READ: Mengambil seluruh transaksi
    public List<Transaksi> ambilSemua() throws SQLException {

        List<Transaksi> daftar = new ArrayList<>();

        String sql = """
            SELECT * FROM transaksi
            ORDER BY tanggal DESC, id DESC
            """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                int tugasId = rs.getInt("tugas_id");

                Integer idTugas = rs.wasNull() ? null : tugasId;

                Transaksi transaksi = new Transaksi(
                    rs.getInt("id"),
                    LocalDate.parse(rs.getString("tanggal")),
                    rs.getLong("jumlah"),
                    rs.getInt("kategori_id"),
                    idTugas,
                    rs.getString("catatan")
                );

                daftar.add(transaksi);
            }
        }

        return daftar;
    }

    public java.util.List<Transaksi> ambilSemuaDenganDetail() throws Exception {
        java.util.List<Transaksi> daftar = new java.util.ArrayList<>();

        String sql = """
            SELECT t.id, t.tanggal, t.jumlah, t.kategori_id,
                t.tugas_id, t.catatan
            FROM transaksi t
            ORDER BY t.tanggal DESC
        """;

        try (
            java.sql.Connection conn = database.Database.connect();
            java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
            java.sql.ResultSet rs = stmt.executeQuery()
        ) {
            while (rs.next()) {
                Integer tugasId = rs.getObject("tugas_id") == null
                    ? null : rs.getInt("tugas_id");

                daftar.add(new Transaksi(
                    rs.getInt("id"),
                    java.time.LocalDate.parse(rs.getString("tanggal")),
                    rs.getLong("jumlah"),
                    rs.getInt("kategori_id"),
                    tugasId,
                    rs.getString("catatan")
                ));
            }
        }

        return daftar;
    }


    // UPDATE: Mengubah transaksi

    public void ubah(Transaksi transaksi) throws Exception {
        String sql = """
            UPDATE transaksi
            SET tanggal = ?, jumlah = ?, kategori_id = ?,
                tugas_id = ?, catatan = ?
            WHERE id = ?
        """;

        try (
            Connection conn = Database.connect();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setString(1, transaksi.getTanggal().toString());
            stmt.setLong(2, transaksi.getJumlah());
            stmt.setInt(3, transaksi.getKategoriId());

            if (transaksi.getTugasId() == null) {
                stmt.setNull(4, java.sql.Types.INTEGER);
            } else {
                stmt.setInt(4, transaksi.getTugasId());
            }

            stmt.setString(5, transaksi.getCatatan());
            stmt.setInt(6, transaksi.getId());

            stmt.executeUpdate();
        }
    }


    // DELETE: Menghapus transaksi
    public void hapus(int id) throws SQLException {

        String sql = "DELETE FROM transaksi WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    public Transaksi ambilBerdasarkanId(int id) throws Exception {
        String sql = "SELECT * FROM transaksi WHERE id = ?";

        try (
            Connection conn = Database.connect();
            PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Integer tugasId = rs.getObject("tugas_id") == null
                        ? null : rs.getInt("tugas_id");

                    return new Transaksi(
                        rs.getInt("id"),
                        LocalDate.parse(rs.getString("tanggal")),
                        rs.getLong("jumlah"),
                        rs.getInt("kategori_id"),
                        tugasId,
                        rs.getString("catatan")
                    );
                }
            }
        }

        return null;
    }

    public java.util.Map<String, Long> ambilPengeluaranPerKategori(
        LocalDate tanggal
    ) throws SQLException {
        java.util.Map<String, Long> hasil = new java.util.LinkedHashMap<>();
        String sql = """
            SELECT k.nama, COALESCE(SUM(t.jumlah), 0) AS total
            FROM transaksi t
            JOIN kategori k ON k.id = t.kategori_id
            WHERE k.jenis = 'PENGELUARAN'
              AND t.tanggal >= ? AND t.tanggal < ?
            GROUP BY k.nama
            ORDER BY total DESC
            """;
        LocalDate awal = tanggal.withDayOfMonth(1);
        LocalDate akhir = awal.plusMonths(1);
        try (Connection conn = Database.connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, awal.toString());
            stmt.setString(2, akhir.toString());
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    hasil.put(rs.getString("nama"), rs.getLong("total"));
                }
            }
        }
        return hasil;
    }
    

}
