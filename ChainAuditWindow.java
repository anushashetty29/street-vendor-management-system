import javax.swing.*;
    import javax.swing.table.*;
    import java.awt.*;
    import java.sql.*;
    import java.security.*;

public class ChainAuditWindow {
    {
        System.out.println("[DEBUG] ChainAuditWindow constructor called");
    }

        public static void main(String[] args) {
            new ChainAuditWindow();
        }

    ChainAuditWindow() {

        JFrame frame = new JFrame("Certificate Chain Audit");
        frame.setSize(800, 450);
        frame.setLayout(new BorderLayout());

        String[] cols = {"ID", "Vendor Name", "Zone", "Business", "Hash Preview", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        loadChainData(model);

        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Monospaced", Font.PLAIN, 13));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = (String) t.getModel().getValueAt(row, 5);
                if (status.equals("✓ Valid")) {
                    c.setBackground(new Color(220, 255, 220));
                    c.setForeground(new Color(0, 100, 0));
                } else {
                    c.setBackground(new Color(255, 210, 210));
                    c.setForeground(new Color(150, 0, 0));
                }
                return c;
            }
        });

        JButton auditBtn = new JButton("🔍 Run Audit");
        auditBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        auditBtn.addActionListener(e -> {
            loadChainData(model); // Reset status before audit
            boolean valid = runAudit(model);
            model.fireTableDataChanged(); // Force a table refresh
            if (valid) {
                JOptionPane.showMessageDialog(frame,
                    "✅ Chain is intact! No tampering detected.",
                    "Audit Result", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(frame,
                    "🚨 TAMPER DETECTED! Chain is broken!",
                    "Audit Result", JOptionPane.ERROR_MESSAGE);
            }
        });

        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.add(auditBtn, BorderLayout.SOUTH);
        frame.setVisible(true);
    }

    private void loadChainData(DefaultTableModel model) {
        model.setRowCount(0);
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT id, name, zone, business_type, curr_hash FROM vendors ORDER BY id"
            );
            while (rs.next()) {
                String hash = rs.getString("curr_hash");
                String hashPreview = hash != null ? hash.substring(0, 12) + "..." : "N/A";
                model.addRow(new Object[]{
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("zone"),
                    rs.getString("business_type"),
                    hashPreview,
                    "✓ Valid"
                });
            }
            stmt.close();
        } catch (Exception ex) {
            ex.printStackTrace();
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

    private boolean runAudit(DefaultTableModel model) {
        Connection conn = null;
        Statement stmt = null;
        ResultSet rs = null;
        boolean chainValid = true;
        StringBuilder tamperDetails = new StringBuilder(); // To store details of tampered blocks

        try {
            conn = DBConnection.getConnection();
            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT * FROM vendors ORDER BY id");

            String expectedPrev = "000000";
            int row = 0;
            while (rs.next()) {
                String name = rs.getString("name");
                String phone = rs.getString("phone");
                String business = rs.getString("business_type");
                String zone = rs.getString("zone");
                String govId = rs.getString("gov_id");
                String location = rs.getString("location");
                String timestamp = rs.getString("created_at");
                String prevHash = rs.getString("prev_hash");
                String storedHash = rs.getString("curr_hash");

                // Hash calculation must match RegisterPage.java
                String data = name + phone + business + zone + govId + location + timestamp;

                MessageDigest md = MessageDigest.getInstance("SHA-256");
                byte[] hashBytes = md.digest((expectedPrev + data).getBytes("UTF-8"));
                StringBuilder recomputed = new StringBuilder();
                for (byte b : hashBytes)
                    recomputed.append(String.format("%02x", b));

                boolean blockValid = recomputed.toString().equals(storedHash) && prevHash.equals(expectedPrev);

                if (!blockValid) {
                    chainValid = false;
                    model.setValueAt("⚠ TAMPERED", row, 5);

                    // Add details of the tampered block
                    tamperDetails.append("Row ").append(row + 1).append(":\n");
                    tamperDetails.append("  Name: ").append(name).append("\n");
                    tamperDetails.append("  Phone: ").append(phone).append("\n");
                    tamperDetails.append("  Business: ").append(business).append("\n");
                    tamperDetails.append("  Zone: ").append(zone).append("\n");
                    tamperDetails.append("  GovId: ").append(govId).append("\n");
                    tamperDetails.append("  Location: ").append(location).append("\n");
                    tamperDetails.append("  Timestamp: ").append(timestamp).append("\n");
                    tamperDetails.append("  Expected Prev Hash: ").append(expectedPrev).append("\n");
                    tamperDetails.append("  Stored Prev Hash: ").append(prevHash).append("\n");
                    tamperDetails.append("  Recomputed Hash: ").append(recomputed.toString()).append("\n");
                    tamperDetails.append("  Stored Hash: ").append(storedHash).append("\n\n");

                    // Ask user if they want to add tampered vendor details
                    int response = JOptionPane.showConfirmDialog(null,
                        "🚨 TAMPER DETECTED! Chain is broken!\nDetails:\n" + tamperDetails.toString() +
                        "\nDo you want to add this vendor with tampered details?",
                        "Audit Result", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

                    if (response == JOptionPane.YES_OPTION) {
                        // Allow user to add tampered vendor details
                        System.out.println("[DEBUG] User chose to add tampered vendor details.");
                        // Add logic here to handle adding tampered vendor details if needed
                    } else {
                        System.out.println("[DEBUG] User chose not to add tampered vendor details.");
                    }
                }

                expectedPrev = storedHash;
                row++;
            }
            // Ensure table repaint after audit
            model.fireTableDataChanged();
        } catch (Exception ex) {
            ex.printStackTrace();
            chainValid = false;
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return chainValid;
    }
}