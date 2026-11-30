
package repository;

import database.Database;
import model.Kategori;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KategoriRepository {

    // CREATE: Menambahkan kategori
    public void tambah(Kategori kategori) throws SQLException {

        String sql = "INSERT INTO kategori (nama, jenis) VALUES (?, ?)";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, kategori.getNama());
            pstmt.setString(2, kategori.getJenis());

            pstmt.executeUpdate();
        }
    }

    // READ: Mengambil seluruh kategori
    public List<Kategori> ambilSemua() throws SQLException {

        List<Kategori> daftar = new ArrayList<>();

        String sql = "SELECT * FROM kategori ORDER BY nama ASC";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Kategori kategori = new Kategori(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("jenis")
                );

                daftar.add(kategori);
            }
        }

        return daftar;
    }

    public Kategori ambilBerdasarkanId(int id) throws SQLException {
        String sql = "SELECT * FROM kategori WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new Kategori(
                        rs.getInt("id"),
                        rs.getString("nama"),
                        rs.getString("jenis")
                    );
                }
            }
        }

        return null;
    }

    // UPDATE: Mengubah kategori
    public void ubah(Kategori kategori) throws SQLException {

        String sql = """
            UPDATE kategori
            SET nama = ?, jenis = ?
            WHERE id = ?
            """;

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, kategori.getNama());
            pstmt.setString(2, kategori.getJenis());
            pstmt.setInt(3, kategori.getId());

            pstmt.executeUpdate();
        }
    }

    // DELETE: Menghapus kategori
    public void hapus(int id) throws SQLException {

        String sql = "DELETE FROM kategori WHERE id = ?";

        try (Connection conn = Database.connect();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }
}
