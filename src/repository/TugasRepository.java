
package repository;

import database.Database;
import model.Tugas;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TugasRepository {

    // CREATE: Menambahkan tugas
    public void tambah(Tugas tugas) throws SQLException {

        String sql = """
            INSERT INTO tugas
            (judul, mata_kuliah, tenggat, prioritas, selesai)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tugas.getJudul());
            pstmt.setString(2, tugas.getMataKuliah());
            pstmt.setString(3, tugas.getTenggat().toString());
            pstmt.setString(4, tugas.getPrioritas());
            pstmt.setInt(5, tugas.isSelesai() ? 1 : 0);

            pstmt.executeUpdate();
        }
    }

    // READ: Mengambil semua tugas
    public List<Tugas> ambilSemua() throws SQLException {

        List<Tugas> daftar = new ArrayList<>();

        String sql = "SELECT * FROM tugas ORDER BY tenggat ASC";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {

                Tugas tugas = new Tugas(
                    rs.getInt("id"),
                    rs.getString("judul"),
                    rs.getString("mata_kuliah"),
                    LocalDate.parse(rs.getString("tenggat")),
                    rs.getString("prioritas"),
                    rs.getInt("selesai") == 1
                );

                daftar.add(tugas);
            }
        }

        return daftar;
    }

    // UPDATE: Mengubah tugas
    public void ubah(Tugas tugas) throws SQLException {

        String sql = """
            UPDATE tugas
            SET judul = ?,
                mata_kuliah = ?,
                tenggat = ?,
                prioritas = ?,
                selesai = ?
            WHERE id = ?
            """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tugas.getJudul());
            pstmt.setString(2, tugas.getMataKuliah());
            pstmt.setString(3, tugas.getTenggat().toString());
            pstmt.setString(4, tugas.getPrioritas());
            pstmt.setInt(5, tugas.isSelesai() ? 1 : 0);
            pstmt.setInt(6, tugas.getId());

            pstmt.executeUpdate();
        }
    }

    // DELETE: Menghapus tugas
    public void hapus(int id) throws SQLException {

        String sql = "DELETE FROM tugas WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    // Menandai tugas selesai atau belum selesai
    public void ubahStatus(int id, boolean selesai) throws SQLException {

        String sql = "UPDATE tugas SET selesai = ? WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, selesai ? 1 : 0);
            pstmt.setInt(2, id);

            pstmt.executeUpdate();
        }
    }

    public java.util.Map<Integer, Long> ambilTotalBiayaPerTugas()
        throws SQLException {
        java.util.Map<Integer, Long> hasil = new java.util.HashMap<>();
        String sql = """
            SELECT tugas_id, COALESCE(SUM(jumlah), 0) AS total
            FROM transaksi
            WHERE tugas_id IS NOT NULL
            GROUP BY tugas_id
            """;
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                hasil.put(rs.getInt("tugas_id"), rs.getLong("total"));
            }
        }
        return hasil;
    }

    public List<Tugas> ambilTenggatTerdekat(int batas)
        throws SQLException {
        List<Tugas> daftar = new ArrayList<>();
        String sql = """
            SELECT * FROM tugas
            WHERE selesai = 0
              AND tenggat >= ?
            ORDER BY tenggat ASC
            LIMIT ?
            """;
        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, LocalDate.now().toString());
            pstmt.setInt(2, batas);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    daftar.add(new Tugas(
                        rs.getInt("id"),
                        rs.getString("judul"),
                        rs.getString("mata_kuliah"),
                        LocalDate.parse(rs.getString("tenggat")),
                        rs.getString("prioritas"),
                        rs.getInt("selesai") == 1
                    ));
                }
            }
        }
        return daftar;
    }
}
