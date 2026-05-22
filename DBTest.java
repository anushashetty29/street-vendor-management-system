import java.sql.*;

public class DBTest {
    public static void main(String[] args) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.createStatement();

            // Check if 'location' column exists
            rs = stmt.executeQuery("PRAGMA table_info(vendors);");
            boolean hasLocation = false;
            while (rs.next()) {
                if ("location".equalsIgnoreCase(rs.getString("name"))) {
                    hasLocation = true;
                    break;
                }
            }
            rs.close();

            if (!hasLocation) {
                System.out.println("Adding 'location' column to vendors table...");
                stmt.executeUpdate("ALTER TABLE vendors ADD COLUMN location TEXT;");
                System.out.println("'location' column added successfully.");
            } else {
                System.out.println("'location' column already exists.");
            }

            // Print schema after change
            rs = stmt.executeQuery("PRAGMA table_info(vendors);");
            System.out.println("Schema of 'vendors' table:");
            while (rs.next()) {
                System.out.println("Column: " + rs.getString("name") + ", Type: " + rs.getString("type"));
            }

            ResultSet rs2 = conn.createStatement().executeQuery(
                "SELECT * FROM vendors"
            );
            System.out.println("=== Vendors in Database ===");
            int count = 0;
            while (rs2.next()) {
                count++;
                System.out.println(
                    "ID: " + rs2.getString("id") +
                    " Name: " + rs2.getString("name") +
                    " Zone: " + rs2.getString("zone") +
                    " Status: " + rs2.getString("status")
                );
            }
            System.out.println("Total: " + count + " vendors");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}