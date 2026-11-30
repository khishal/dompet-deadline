
package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Database {

    private static final String DB_DIR =
            System.getProperty("user.home") + "/DompetDeadline";

    private static final String DB_URL =
            "jdbc:sqlite:" + DB_DIR + "/dompet_deadline.db";

    public static Path getDatabasePath() {
        return Path.of(DB_DIR, "dompet_deadline.db");
    }

    public static Connection connect() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);

        try (var stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        return conn;
    }

    public static void initialize() {
        try {
            Files.createDirectories(Path.of(DB_DIR));

            try (Connection conn = connect()) {
                System.out.println("Database berhasil terhubung!");
            }

        } catch (Exception e) {
            System.out.println("Gagal menghubungkan database: "
                    + e.getMessage());
        }
    }
}
