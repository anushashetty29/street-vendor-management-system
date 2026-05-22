import java.sql.*;

public class DBConnection {

    public static Connection getConnection() {
        Connection conn = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:streetvendor.db");
            
            // 🔧 Use a single optimized statement for initialization
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA journal_mode=WAL;");
                stmt.execute("PRAGMA busy_timeout=5000;");
                stmt.execute("PRAGMA synchronous=NORMAL;");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return conn;
    }

    private static Connection getSimpleConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection("jdbc:sqlite:streetvendor.db");
            try (Statement stmt = conn.createStatement()) {
                stmt.execute("PRAGMA busy_timeout=5000;");
            }
            return conn;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void createTables() {
        Connection conn = null;
        try {
            conn = getSimpleConnection();
            if (conn == null) return;
            
            try (Statement stmt = conn.createStatement()) {
                // ✅ NO DROP TABLE - data is preserved across runs
                stmt.execute(
                    "CREATE TABLE IF NOT EXISTS vendors (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT," +
                    "phone TEXT," +
                    "email TEXT," +
                    "business_type TEXT," +
                    "street TEXT," +
                "zone TEXT," +
                "status TEXT DEFAULT 'Pending'," +
                "expiry_date TEXT," +
                "gov_id TEXT," +
                "photo_path TEXT," +
                "gov_id_path TEXT," +
                "prev_hash TEXT," +
                "curr_hash TEXT," +
                "created_at TEXT)"
            );

            System.out.println("✓ Tables ready! Database initialized.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }
}