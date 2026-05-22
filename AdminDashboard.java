import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class AdminDashboard {

    AdminDashboard() {

        JFrame frame = new JFrame("Admin Dashboard");
        frame.setSize(420, 640);
        frame.setLayout(null);

        JLabel title = new JLabel("Admin Dashboard");
        title.setBounds(130, 20, 200, 30);
        title.setFont(new Font("SansSerif", Font.BOLD, 16));

        JLabel totalLabel = new JLabel("Total: 0");
        totalLabel.setBounds(30, 60, 80, 25);
        totalLabel.setForeground(new Color(0, 0, 150));

        JLabel approvedLabel = new JLabel("Approved: 0");
        approvedLabel.setBounds(115, 60, 100, 25);
        approvedLabel.setForeground(new Color(0, 130, 0));

        JLabel pendingLabel = new JLabel("Pending: 0");
        pendingLabel.setBounds(220, 60, 90, 25);
        pendingLabel.setForeground(new Color(150, 100, 0));

        JLabel rejectedLabel = new JLabel("Rejected: 0");
        rejectedLabel.setBounds(315, 60, 90, 25);
        rejectedLabel.setForeground(new Color(150, 0, 0));

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                "SELECT COUNT(*) as total, " +
                "SUM(CASE WHEN status='Approved' THEN 1 ELSE 0 END) as approved, " +
                "SUM(CASE WHEN status='Pending' THEN 1 ELSE 0 END) as pending, " +
                "SUM(CASE WHEN status='Rejected' THEN 1 ELSE 0 END) as rejected " +
                "FROM vendors"
            );
            if (rs.next()) {
                totalLabel.setText("Total: " + rs.getInt("total"));
                approvedLabel.setText("Approved: " + rs.getInt("approved"));
                pendingLabel.setText("Pending: " + rs.getInt("pending"));
                rejectedLabel.setText("Rejected: " + rs.getInt("rejected"));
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

        JButton viewBtn = new JButton("View Vendors");
        viewBtn.setBounds(100, 100, 200, 40);

        JButton searchBtn = new JButton("Search Vendor");
        searchBtn.setBounds(100, 160, 200, 40);

        JButton zoneBtn = new JButton("Zone Status");
        zoneBtn.setBounds(100, 220, 200, 40);

        JButton approveBtn = new JButton("Approve Vendor");
        approveBtn.setBounds(100, 280, 200, 40);

        JButton rejectBtn = new JButton("Reject Vendor");
        rejectBtn.setBounds(100, 340, 200, 40);

        JButton chainBtn = new JButton("Certificate Chain Audit");
        chainBtn.setBounds(100, 400, 200, 40);

        JButton qrBtn = new JButton("Generate Certificate");
        qrBtn.setBounds(100, 460, 200, 40);

        JButton emailConfigBtn = new JButton("Configure Email");
        emailConfigBtn.setBounds(100, 520, 200, 40);

        JButton expiryBtn = new JButton("License Expiry Alert");
        expiryBtn.setBounds(100, 575, 200, 40);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setBounds(100, 630, 200, 40);

        frame.add(title);
        frame.add(totalLabel);
        frame.add(approvedLabel);
        frame.add(pendingLabel);
        frame.add(rejectedLabel);
        frame.add(viewBtn);
        frame.add(searchBtn);
        frame.add(zoneBtn);
        frame.add(approveBtn);
        frame.add(rejectBtn);
        frame.add(chainBtn);
        frame.add(qrBtn);
        frame.add(emailConfigBtn);
        frame.add(expiryBtn);
        frame.add(logoutBtn);

        viewBtn.addActionListener(e -> {
            JFrame tableFrame = new JFrame("Vendor List");
            tableFrame.setSize(1000, 500);
            tableFrame.setLayout(new BorderLayout());

            String[] cols = {"ID", "Name", "Phone", "Business",
                           "Zone", "Gov ID", "Status", "Expiry",
                           "Photo", "ID Doc"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };

            Connection vendorsConn = null;
            try {
                vendorsConn = DBConnection.getConnection();
                Statement stmt = vendorsConn.createStatement();
                ResultSet rs = stmt.executeQuery(
                    "SELECT id, name, phone, business_type, zone, gov_id, " +
                    "status, expiry_date, photo_path, gov_id_path FROM vendors"
                );
                while (rs.next()) {
                    String photoPath = rs.getString("photo_path");
                    String govIdPath = rs.getString("gov_id_path");
                    model.addRow(new Object[]{
                        rs.getString("id"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("business_type"),
                        rs.getString("zone"),
                        rs.getString("gov_id"),
                        rs.getString("status"),
                        rs.getString("expiry_date"),
                        photoPath != null && !photoPath.isEmpty() ? "Uploaded" : "None",
                        govIdPath != null && !govIdPath.isEmpty() ? "Uploaded" : "None"
                    });
                }
                stmt.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                if (vendorsConn != null) {
                    try {
                        vendorsConn.close();
                    } catch (SQLException ex2) {
                        ex2.printStackTrace();
                    }
                }
            }

            JTable table = new JTable(model);
            table.setRowHeight(30);
            table.setFont(new Font("SansSerif", Font.PLAIN, 13));
            table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(JTable t, Object val,
                        boolean sel, boolean foc, int row, int col) {
                    Component c = super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                    String status = (String) t.getModel().getValueAt(row, 6);
                    if ("Approved".equals(status)) {
                        c.setBackground(new Color(220, 255, 220));
                    } else if ("Rejected".equals(status)) {
                        c.setBackground(new Color(255, 210, 210));
                    } else {
                        c.setBackground(new Color(255, 255, 200));
                    }
                    return c;
                }
            });

            // View Documents button
            JButton viewDocsBtn = new JButton("View Selected Vendor Documents");
            viewDocsBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
            viewDocsBtn.setBackground(new Color(0, 100, 180));
            viewDocsBtn.setForeground(Color.WHITE);

            viewDocsBtn.addActionListener(ev -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(tableFrame,
                        "Please select a vendor first!");
                    return;
                }

                String vendorName = (String) model.getValueAt(selectedRow, 1);
                String govId = (String) model.getValueAt(selectedRow, 5);

                Connection docConn = null;
                try {
                    docConn = DBConnection.getConnection();
                    Statement docStmt = docConn.createStatement();
                    ResultSet rs = docStmt.executeQuery(
                        "SELECT photo_path, gov_id_path FROM vendors " +
                        "WHERE name='" + vendorName + "'"
                    );

                    if (rs.next()) {
                        String photoPath = rs.getString("photo_path");
                        String govIdPath = rs.getString("gov_id_path");

                        // Document viewer window
                        JFrame docFrame = new JFrame(
                            "Documents — " + vendorName);
                        docFrame.setSize(650, 500);
                        docFrame.setLayout(null);
                        docFrame.getContentPane().setBackground(
                            new Color(240, 248, 255));

                        // Vendor name header
                        JLabel nameHeader = new JLabel("Vendor: " + vendorName);
                        nameHeader.setBounds(20, 10, 400, 30);
                        nameHeader.setFont(new Font("SansSerif", Font.BOLD, 16));
                        nameHeader.setForeground(new Color(0, 51, 102));

                        JLabel govIdHeader = new JLabel("Gov ID: " + govId);
                        govIdHeader.setBounds(20, 45, 400, 25);
                        govIdHeader.setFont(new Font("SansSerif", Font.PLAIN, 13));

                        // Vendor Photo section
                        JLabel photoTitle = new JLabel("Vendor Photo");
                        photoTitle.setBounds(20, 85, 200, 25);
                        photoTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
                        photoTitle.setForeground(new Color(0, 51, 102));

                        JLabel photoBox = new JLabel();
                        photoBox.setBounds(20, 115, 250, 300);
                        photoBox.setBorder(BorderFactory.createLineBorder(
                            new Color(0, 51, 102), 2));
                        photoBox.setHorizontalAlignment(JLabel.CENTER);
                        photoBox.setBackground(Color.WHITE);
                        photoBox.setOpaque(true);

                        if (photoPath != null && !photoPath.isEmpty()) {
                            try {
                                ImageIcon icon = new ImageIcon(photoPath);
                                Image scaled = icon.getImage()
                                    .getScaledInstance(246, 296, Image.SCALE_SMOOTH);
                                photoBox.setIcon(new ImageIcon(scaled));
                            } catch (Exception ex) {
                                photoBox.setText("Photo Error");
                            }
                        } else {
                            photoBox.setText("No Photo Uploaded");
                        }

                        // Gov ID Document section
                        JLabel govIdDocTitle = new JLabel("Government ID Document");
                        govIdDocTitle.setBounds(310, 85, 300, 25);
                        govIdDocTitle.setFont(new Font("SansSerif", Font.BOLD, 13));
                        govIdDocTitle.setForeground(new Color(0, 51, 102));

                        JLabel govIdBox = new JLabel();
                        govIdBox.setBounds(310, 115, 300, 300);
                        govIdBox.setBorder(BorderFactory.createLineBorder(
                            new Color(0, 51, 102), 2));
                        govIdBox.setHorizontalAlignment(JLabel.CENTER);
                        govIdBox.setBackground(Color.WHITE);
                        govIdBox.setOpaque(true);

                        if (govIdPath != null && !govIdPath.isEmpty()) {
                            if (govIdPath.toLowerCase().endsWith(".pdf")) {
                                // PDF file - show open button
                                govIdBox.setText("<html><center>PDF Document<br><br>" +
                                    "Click button below<br>to open</center></html>");
                                JButton openPdfBtn = new JButton("Open PDF Document");
                                openPdfBtn.setBounds(330, 430, 200, 35);
                                openPdfBtn.setBackground(new Color(0, 100, 180));
                                openPdfBtn.setForeground(Color.WHITE);
                                openPdfBtn.addActionListener(evt -> {
                                    try {
                                        Desktop.getDesktop().open(new File(govIdPath));
                                    } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(docFrame,
                                            "Cannot open file!");
                                    }
                                });
                                docFrame.add(openPdfBtn);
                            } else {
                                // Image file - show directly
                                try {
                                    ImageIcon icon = new ImageIcon(govIdPath);
                                    Image scaled = icon.getImage()
                                        .getScaledInstance(296, 296, Image.SCALE_SMOOTH);
                                    govIdBox.setIcon(new ImageIcon(scaled));
                                } catch (Exception ex) {
                                    govIdBox.setText("Document Error");
                                }
                                JButton openDocBtn = new JButton("Open Full Size Document");
                                openDocBtn.setBounds(330, 430, 200, 35);
                                openDocBtn.setBackground(new Color(0, 100, 180));
                                openDocBtn.setForeground(Color.WHITE);
                                openDocBtn.addActionListener(evt -> {
                                    try {
                                        Desktop.getDesktop().open(new File(govIdPath));
                                    } catch (Exception ex) {
                                        JOptionPane.showMessageDialog(docFrame,
                                            "Cannot open file!");
                                    }
                                });
                                docFrame.add(openDocBtn);
                            }
                        } else {
                            govIdBox.setText("No Document Uploaded");
                        }

                        // Open full size buttons
                        JButton openPhotoBtn = new JButton("Open Full Size Photo");
                        openPhotoBtn.setBounds(20, 430, 200, 35);
                        openPhotoBtn.setBackground(new Color(0, 130, 0));
                        openPhotoBtn.setForeground(Color.WHITE);
                        openPhotoBtn.addActionListener(evt -> {
                            try {
                                if (photoPath != null && !photoPath.isEmpty()) {
                                    Desktop.getDesktop().open(new File(photoPath));
                                } else {
                                    JOptionPane.showMessageDialog(docFrame,
                                        "No photo available!");
                                }
                            } catch (Exception ex) {
                                JOptionPane.showMessageDialog(docFrame,
                                    "Cannot open file!");
                            }
                        });

                        docFrame.add(nameHeader);
                        docFrame.add(govIdHeader);
                        docFrame.add(photoTitle);
                        docFrame.add(photoBox);
                        docFrame.add(govIdDocTitle);
                        docFrame.add(govIdBox);
                        docFrame.add(openPhotoBtn);
                        docFrame.setVisible(true);
                    }
                    docStmt.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    if (docConn != null) {
                        try {
                            docConn.close();
                        } catch (SQLException closeEx) {
                            closeEx.printStackTrace();
                        }
                    }
                }
            });

            JLabel hint = new JLabel(
                "  Select a vendor and click button to view documents");
            hint.setFont(new Font("SansSerif", Font.ITALIC, 11));
            hint.setForeground(Color.GRAY);

            JPanel bottomPanel = new JPanel(new BorderLayout());
            bottomPanel.add(viewDocsBtn, BorderLayout.CENTER);
            bottomPanel.add(hint, BorderLayout.SOUTH);

            tableFrame.add(new JScrollPane(table), BorderLayout.CENTER);
            tableFrame.add(bottomPanel, BorderLayout.SOUTH);
            tableFrame.setVisible(true);
        });

        searchBtn.addActionListener(e -> {
            String keyword = JOptionPane.showInputDialog(frame,
                "Enter vendor name or zone to search:");
            if (keyword != null && !keyword.isEmpty()) {
                JFrame searchFrame = new JFrame("Search Results: " + keyword);
                searchFrame.setSize(900, 400);
                searchFrame.setLayout(new BorderLayout());

                String[] cols = {"ID", "Name", "Phone", "Business",
                               "Zone", "Gov ID", "Status"};
                DefaultTableModel model = new DefaultTableModel(cols, 0) {
                    public boolean isCellEditable(int r, int c) { return false; }
                };

                Connection searchConn = null;
                try {
                    searchConn = DBConnection.getConnection();
                    PreparedStatement ps = searchConn.prepareStatement(
                        "SELECT id, name, phone, business_type, zone, gov_id, status " +
                        "FROM vendors WHERE name LIKE ? OR zone LIKE ?"
                    );
                    ps.setString(1, "%" + keyword + "%");
                    ps.setString(2, "%" + keyword + "%");
                    ResultSet rs = ps.executeQuery();
                    while (rs.next()) {
                        model.addRow(new Object[]{
                            rs.getString("id"),
                            rs.getString("name"),
                            rs.getString("phone"),
                            rs.getString("business_type"),
                            rs.getString("zone"),
                            rs.getString("gov_id"),
                            rs.getString("status")
                        });
                    }
                    ps.close();
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    if (searchConn != null) {
                        try {
                            searchConn.close();
                        } catch (SQLException sqlEx) {
                            sqlEx.printStackTrace();
                        }
                    }
                }

                if (model.getRowCount() == 0) {
                    JOptionPane.showMessageDialog(frame,
                        "No vendors found for: " + keyword);
                    return;
                }

                JTable table = new JTable(model);
                table.setRowHeight(28);
                searchFrame.add(new JScrollPane(table), BorderLayout.CENTER);
                searchFrame.setVisible(true);
            }
        });

        zoneBtn.addActionListener(e -> {
            JFrame zoneFrame = new JFrame("Zone Status");
            zoneFrame.setSize(400, 300);
            zoneFrame.setLayout(new BorderLayout());

            String[] cols = {"Zone", "Vendors", "Capacity", "Status"};
            DefaultTableModel model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };

            String[] zoneList = {"Zone A", "Zone B", "Zone C", "Zone D"};
            Connection statusConn = null;
            try {
                statusConn = DBConnection.getConnection();
                for (String z : zoneList) {
                    Statement stmt = statusConn.createStatement();
                    ResultSet rs = stmt.executeQuery(
                        "SELECT COUNT(*) as count FROM vendors WHERE zone='" + z +
                        "' AND status != 'Rejected'"
                    );
                    rs.next();
                    int count = rs.getInt("count");
                    String status;
                    if (count >= 3) status = "FULL";
                    else if (count == 2) status = "Almost Full";
                    else status = "Available";
                    model.addRow(new Object[]{z, count, "3", status});
                    stmt.close();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            } finally {
                if (statusConn != null) {
                    try {
                        statusConn.close();
                    } catch (SQLException ex2) {
                        ex2.printStackTrace();
                    }
                }
            }

            JTable table = new JTable(model);
            table.setRowHeight(35);
            table.setFont(new Font("SansSerif", Font.PLAIN, 14));
            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(JTable t, Object val,
                        boolean sel, boolean foc, int row, int col) {
                    Component c = super.getTableCellRendererComponent(
                        t, val, sel, foc, row, col);
                    String status = (String) t.getModel().getValueAt(row, 3);
                    if (status.contains("FULL"))
                        c.setBackground(new Color(255, 210, 210));
                    else if (status.contains("Almost"))
                        c.setBackground(new Color(255, 240, 180));
                    else
                        c.setBackground(new Color(220, 255, 220));
                    return c;
                }
            });

            zoneFrame.add(new JScrollPane(table), BorderLayout.CENTER);
            zoneFrame.setVisible(true);
        });

        approveBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(frame,
                "Enter Vendor ID to Approve:");
            if (id != null && !id.isEmpty()) {
                Connection appConn = null;
                try {
                    appConn = DBConnection.getConnection();
                    PreparedStatement ps = appConn.prepareStatement(
                        "UPDATE vendors SET status='Approved' WHERE id=?"
                    );
                    ps.setString(1, id);
                    ps.executeUpdate();
                    ps.close();
                    JOptionPane.showMessageDialog(frame,
                        "Vendor " + id + " Approved!");
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    if (appConn != null) {
                        try {
                            appConn.close();
                        } catch (SQLException ex2) {
                            ex2.printStackTrace();
                        }
                    }
                }
            }
        });

        rejectBtn.addActionListener(e -> {
            String id = JOptionPane.showInputDialog(frame,
                "Enter Vendor ID to Reject:");
            if (id != null && !id.isEmpty()) {
                Connection rejectConn = null;
                try {
                    rejectConn = DBConnection.getConnection();
                    PreparedStatement ps = rejectConn.prepareStatement(
                        "UPDATE vendors SET status='Rejected' WHERE id=?"
                    );
                    ps.setString(1, id);
                    ps.executeUpdate();
                    ps.close();
                    JOptionPane.showMessageDialog(frame,
                        "Vendor " + id + " Rejected!");
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    if (rejectConn != null) {
                        try {
                            rejectConn.close();
                        } catch (SQLException sqlEx) {
                            sqlEx.printStackTrace();
                        }
                    }
                }
            }
        });

        chainBtn.addActionListener(e -> new ChainAuditWindow());
        qrBtn.addActionListener(e -> new QRCodeGenerator());
        
        emailConfigBtn.addActionListener(e -> {
            JPanel setupPanel = new JPanel(new GridLayout(3, 2, 10, 10));
            JTextField emailInput = new JTextField();
            JPasswordField passInput = new JPasswordField();
            
            setupPanel.add(new JLabel("Admin Sender Email:"));
            setupPanel.add(emailInput);
            setupPanel.add(new JLabel("Gmail App Password:"));
            setupPanel.add(passInput);
            setupPanel.add(new JLabel("Note: Use Gmail 'App Password', not regular password."));

            int result = JOptionPane.showConfirmDialog(frame, setupPanel, 
                "Email Account Setup", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            
            if (result == JOptionPane.OK_OPTION) {
                String email = emailInput.getText().trim();
                String password = new String(passInput.getPassword());
                if (email.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(frame, "Email and password cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                EmailService.setCredentials(email, password);
                EmailConfig.saveCredentials(email, password); 
                JOptionPane.showMessageDialog(frame, "Email credentials saved successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        expiryBtn.addActionListener(e -> new LicenseExpiryPanel());

        logoutBtn.addActionListener(e -> {
            new MainPage();
            frame.dispose();
        });

        frame.setVisible(true);
        checkLicenseExpiries(frame);
    }

    private void checkLicenseExpiries(JFrame parent) {
        java.util.List<String[]> expiringVendors = new java.util.ArrayList<>();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(
                "SELECT name, phone, email, expiry_date FROM vendors WHERE status = 'Approved' AND " +
                "julianday(expiry_date) - julianday('now') <= 30"
            );
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                expiringVendors.add(new String[]{
                    rs.getString("name"),
                    rs.getString("phone"),
                    rs.getString("email"),
                    rs.getString("expiry_date")
                });
            }
            ps.close();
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

        if (!expiringVendors.isEmpty()) {
            int choice = JOptionPane.showConfirmDialog(parent,
                expiringVendors.size() + " vendor license(s) are expiring soon. Send email notifications?",
                "License Expiry Alert",
                JOptionPane.YES_NO_OPTION);

            if (choice == JOptionPane.YES_OPTION) {
                int successCount = 0;
                for (String[] vendor : expiringVendors) {
                    String vendorName = vendor[0];
                    String recipientEmail = vendor[2];
                    String expiryDateStr = vendor[3];

                    if (recipientEmail != null && !recipientEmail.isEmpty()) {
                        LocalDate expiryDate = LocalDate.parse(expiryDateStr, DateTimeFormatter.ofPattern("yyyy-MM-dd"));
                        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
                        boolean sent = EmailService.sendExpiryNotification(recipientEmail, vendorName, expiryDateStr, daysLeft);
                        if (sent) {
                            successCount++;
                        }
                    }
                }
                JOptionPane.showMessageDialog(parent, successCount + " of " + expiringVendors.size() + " expiry notifications sent successfully.");
            }
        }
    }
}