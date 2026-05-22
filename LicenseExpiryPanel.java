import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;
import java.time.*;
import java.time.temporal.ChronoUnit;

public class LicenseExpiryPanel {

    private JFrame frame;
    private JTable table;
    private DefaultTableModel model;

    LicenseExpiryPanel() {

        frame = new JFrame("License Expiry Alert & Management");
        frame.setSize(900, 500);
        frame.setLayout(new BorderLayout());

        String[] cols = {"ID", "Vendor Name", "Email", "Zone", "Expiry Date", "Days Left", "Status"};
        model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id, name, email, zone, expiry_date FROM vendors ORDER BY expiry_date"
            );

            LocalDate today = LocalDate.now();

            while (rs.next()) {
                String expiryStr = rs.getString("expiry_date");
                LocalDate expiry = LocalDate.parse(expiryStr);
                long daysLeft = ChronoUnit.DAYS.between(today, expiry);

                String status;
                if (daysLeft < 0) {
                    status = "🔴 EXPIRED";
                } else if (daysLeft <= 30) {
                    status = "🟡 EXPIRING SOON";
                } else {
                    status = "🟢 Active";
                }

                model.addRow(new Object[]{
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("zone"),
                    expiryStr,
                    daysLeft + " days",
                    status
                });
            }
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

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 12));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                String status = (String) t.getModel().getValueAt(row, 6);
                if (status.contains("EXPIRED")) {
                    c.setBackground(new Color(255, 200, 200));
                    c.setForeground(new Color(150, 0, 0));
                } else if (status.contains("EXPIRING")) {
                    c.setBackground(new Color(255, 240, 180));
                    c.setForeground(new Color(150, 100, 0));
                } else {
                    c.setBackground(new Color(220, 255, 220));
                    c.setForeground(new Color(0, 100, 0));
                }
                return c;
            }
        });

        JLabel info = new JLabel("  🔴 Expired   🟡 Expiring within 30 days   🟢 Active");
        info.setFont(new Font("SansSerif", Font.PLAIN, 12));

        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(new Color(240, 248, 255));

        JButton sendAllAlertsBtn = new JButton("📧 Send All Alerts");
        sendAllAlertsBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        sendAllAlertsBtn.setBackground(new Color(220, 53, 69));
        sendAllAlertsBtn.setForeground(Color.WHITE);
        sendAllAlertsBtn.setFocusPainted(false);

        JButton sendSelectedBtn = new JButton("📧 Send Selected Alert");
        sendSelectedBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        sendSelectedBtn.setBackground(new Color(255, 193, 7));
        sendSelectedBtn.setForeground(new Color(50, 50, 50));
        sendSelectedBtn.setFocusPainted(false);

        JButton refreshBtn = new JButton("🔄 Refresh");
        refreshBtn.setFont(new Font("SansSerif", Font.BOLD, 12));
        refreshBtn.setBackground(new Color(41, 128, 185));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);

        sendAllAlertsBtn.addActionListener(e -> sendAllExpiryAlerts());
        sendSelectedBtn.addActionListener(e -> sendSelectedExpiryAlert());
        refreshBtn.addActionListener(e -> refreshTable());

        buttonPanel.add(sendAllAlertsBtn);
        buttonPanel.add(sendSelectedBtn);
        buttonPanel.add(refreshBtn);

        frame.add(new JScrollPane(table), BorderLayout.CENTER);
        frame.add(info, BorderLayout.SOUTH);
        frame.add(buttonPanel, BorderLayout.NORTH);
        frame.setVisible(true);
    }

    private void sendAllExpiryAlerts() {
        int count = 0;
        int success = 0;
        Connection conn = null;
        
        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id, name, email, expiry_date FROM vendors"
            );

            LocalDate today = LocalDate.now();

            while (rs.next()) {
                count++;
                String vendorName = rs.getString("name");
                String email = rs.getString("email");
                String expiryStr = rs.getString("expiry_date");
                
                LocalDate expiry = LocalDate.parse(expiryStr);
                long daysLeft = ChronoUnit.DAYS.between(today, expiry);

                boolean sent = EmailService.sendExpiryNotification(email, vendorName, expiryStr, daysLeft);
                if (sent) success++;
            }

            JOptionPane.showMessageDialog(frame,
                "Alerts Sent: " + success + " / " + count + "\n\n" +
                "Successfully sent license expiry notifications.",
                "Alert Status",
                JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                "Error sending alerts: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void sendSelectedExpiryAlert() {
        int selectedRow = table.getSelectedRow();
        
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(frame,
                "Please select a vendor from the table.",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            String vendorName = (String) model.getValueAt(selectedRow, 1);
            String email = (String) model.getValueAt(selectedRow, 2);
            String expiryStr = (String) model.getValueAt(selectedRow, 4);
            String daysLeftStr = (String) model.getValueAt(selectedRow, 5);
            
            long daysLeft = Long.parseLong(daysLeftStr.split(" ")[0]);

            boolean sent = EmailService.sendExpiryNotification(email, vendorName, expiryStr, daysLeft);
            
            if (sent) {
                JOptionPane.showMessageDialog(frame,
                    "Alert sent successfully to:\n" + email,
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(frame,
                    "Failed to send alert to:\n" + email,
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            }

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                "Error: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void refreshTable() {
        model.setRowCount(0); // Clear table
        Connection conn = null;

        try {
            conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT id, name, email, zone, expiry_date FROM vendors ORDER BY expiry_date"
            );

            LocalDate today = LocalDate.now();

            while (rs.next()) {
                String expiryStr = rs.getString("expiry_date");
                LocalDate expiry = LocalDate.parse(expiryStr);
                long daysLeft = ChronoUnit.DAYS.between(today, expiry);

                String status;
                if (daysLeft < 0) {
                    status = "🔴 EXPIRED";
                } else if (daysLeft <= 30) {
                    status = "🟡 EXPIRING SOON";
                } else {
                    status = "🟢 Active";
                }

                model.addRow(new Object[]{
                    rs.getString("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getString("zone"),
                    expiryStr,
                    daysLeft + " days",
                    status
                });
            }
            JOptionPane.showMessageDialog(frame, "Table refreshed!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame, "Error refreshing: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}