import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.*;
import java.security.*;
import java.io.*;
  
public class RegisterPage {

    // Constants
    private static final int FRAME_WIDTH = 520;
    private static final int FRAME_HEIGHT = 680;
    private static final int PHOTO_PREVIEW_SIZE = 120;
    private static final long MAX_FILE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final Color BUTTON_COLOR = new Color(0, 150, 80);
    private static final Color BG_COLOR = new Color(245, 245, 245);
    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 18);
    private static final Font BUTTON_FONT = new Font("SansSerif", Font.BOLD, 14);

    private String photoPath = "";
    private String govIdPath = "";
    private JFrame frame;

    private boolean isValidGovID(String id) {
        return id.matches("\\d{12}") || id.matches("[A-Z]{5}[0-9]{4}[A-Z]");
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }

    private boolean isValidFileName(String fileName) {
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        return extension.matches("jpg|jpeg|png|pdf|doc|docx");
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(frame, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(frame, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    RegisterPage() {

        frame = new JFrame("Street Vendor Registration");
        frame.setSize(FRAME_WIDTH, FRAME_HEIGHT);
        frame.setLayout(null);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.getContentPane().setBackground(BG_COLOR);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Street Vendor Registration");
        title.setBounds(110, 10, 300, 30);
        title.setFont(TITLE_FONT);
        title.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel nameLabel = new JLabel("Full Name:");
        nameLabel.setBounds(30, 60, 120, 25);
        JTextField nameField = new JTextField();
        nameField.setBounds(170, 60, 260, 25);

        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(30, 95, 120, 25);
        JTextField phoneField = new JTextField();
        phoneField.setBounds(170, 95, 260, 25);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 130, 120, 25);
        JTextField emailField = new JTextField();
        emailField.setBounds(170, 130, 260, 25);

        JLabel businessLabel = new JLabel("Business Type:");
        businessLabel.setBounds(30, 165, 120, 25);
        String[] types = {"Food Stall", "Fruits", "Clothes", "Other"};
        JComboBox<String> businessDropdown = new JComboBox<>(types);
        businessDropdown.setBounds(170, 165, 260, 25);

        JLabel otherLabel = new JLabel("If Other:");
        otherLabel.setBounds(30, 200, 120, 25);
        JTextField otherField = new JTextField();
        otherField.setBounds(170, 200, 260, 25);
        otherField.setEnabled(false);

        JLabel locationLabel = new JLabel("Selling Location:");
        locationLabel.setBounds(30, 235, 120, 25);
        JTextField locationField = new JTextField();
        locationField.setBounds(170, 235, 260, 25);

        JLabel zoneLabel = new JLabel("Zone:");
        zoneLabel.setBounds(30, 270, 120, 25);
        String[] zones = {"Zone A", "Zone B", "Zone C", "Zone D"};
        JComboBox<String> zoneDropdown = new JComboBox<>(zones);
        zoneDropdown.setBounds(170, 270, 260, 25);

        JLabel govLabel = new JLabel("Aadhaar/PAN:");
        govLabel.setBounds(30, 305, 120, 25);
        JTextField govField = new JTextField();
        govField.setBounds(170, 305, 260, 25);

        JLabel photoLabel = new JLabel("Vendor Photo:");
        photoLabel.setBounds(30, 340, 120, 25);

        JButton photoBtn = new JButton("Upload");
        photoBtn.setBounds(170, 340, 100, 25);

        JLabel photoStatus = new JLabel("No photo selected");
        photoStatus.setBounds(280, 340, 180, 25);

        JLabel photoPreview = new JLabel("Photo");
        photoPreview.setBounds(170, 375, PHOTO_PREVIEW_SIZE, PHOTO_PREVIEW_SIZE);
        photoPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        photoPreview.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel idLabel = new JLabel("ID Document:");
        idLabel.setBounds(30, 510, 120, 25);

        JButton idBtn = new JButton("Upload");
        idBtn.setBounds(170, 510, 100, 25);

        JLabel idStatus = new JLabel("No file selected");
        idStatus.setBounds(280, 510, 180, 25);

        JButton submitBtn = new JButton("Submit Registration");
        submitBtn.setBounds(160, 560, 200, 40);
        submitBtn.setBackground(BUTTON_COLOR);
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(BUTTON_FONT);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        frame.add(title);
        frame.add(nameLabel); frame.add(nameField);
        frame.add(phoneLabel); frame.add(phoneField);
        frame.add(emailLabel); frame.add(emailField);
        frame.add(businessLabel); frame.add(businessDropdown);
        frame.add(otherLabel); frame.add(otherField);
        frame.add(locationLabel); frame.add(locationField);
        frame.add(zoneLabel); frame.add(zoneDropdown);
        frame.add(govLabel); frame.add(govField);
        frame.add(photoLabel); frame.add(photoBtn); frame.add(photoStatus);
        frame.add(photoPreview);
        frame.add(idLabel); frame.add(idBtn); frame.add(idStatus);
        frame.add(submitBtn);

        businessDropdown.addActionListener(e -> {
            String selected = (String) businessDropdown.getSelectedItem();

            if (selected.equals("Other")) {
                otherField.setEnabled(true);
                zoneDropdown.setSelectedItem("Zone D");
            } else {
                otherField.setEnabled(false);

                if (selected.equals("Food Stall"))
                    zoneDropdown.setSelectedItem("Zone A");
                else if (selected.equals("Fruits"))
                    zoneDropdown.setSelectedItem("Zone B");
                else if (selected.equals("Clothes"))
                    zoneDropdown.setSelectedItem("Zone C");
            }
        });

        photoBtn.addActionListener(e -> handlePhotoUpload(photoStatus, photoPreview));

        idBtn.addActionListener(e -> handleIdUpload(idStatus));

        submitBtn.addActionListener(e -> handleSubmit(nameField, phoneField, emailField,
                businessDropdown, otherField, locationField, zoneDropdown, govField));

        frame.setVisible(true);
    }

    private void handlePhotoUpload(JLabel photoStatus, JLabel photoPreview) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || isValidFileName(f.getName());
            }
            public String getDescription() {
                return "Image Files (jpg, jpeg, png)";
            }
        });

        if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();

            if (file.length() > MAX_FILE_SIZE) {
                showError("File size exceeds 5MB limit!");
                return;
            }

            if (!isValidFileName(file.getName())) {
                showError("Invalid file type! Use jpg, jpeg, or png.");
                return;
            }

            photoPath = file.getAbsolutePath();
            photoStatus.setText(file.getName());

            try {
                ImageIcon icon = new ImageIcon(photoPath);
                Image img = icon.getImage().getScaledInstance(PHOTO_PREVIEW_SIZE, PHOTO_PREVIEW_SIZE, Image.SCALE_SMOOTH);
                photoPreview.setIcon(new ImageIcon(img));
                photoPreview.setText("");
            } catch (Exception ex) {
                showError("Error loading image: " + ex.getMessage());
                photoPath = "";
                photoStatus.setText("No photo selected");
            }
        }
    }

    private void handleIdUpload(JLabel idStatus) {
        JFileChooser fc = new JFileChooser();

        if (fc.showOpenDialog(frame) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();

            if (file.length() > MAX_FILE_SIZE) {
                showError("File size exceeds 5MB limit!");
                return;
            }

            if (!isValidFileName(file.getName())) {
                showError("Invalid file type!");
                return;
            }

            govIdPath = file.getAbsolutePath();
            idStatus.setText(file.getName());
        }
    }

    private void handleSubmit(JTextField nameField, JTextField phoneField, JTextField emailField,
                              JComboBox<String> businessDropdown, JTextField otherField,
                              JTextField locationField, JComboBox<String> zoneDropdown,
                              JTextField govField) {

        String name = nameField.getText().trim();
        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String location = locationField.getText().trim();
        String zone = (String) zoneDropdown.getSelectedItem();
        String govId = govField.getText().trim();

        // Validation
        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() ||
                location.isEmpty() || govId.isEmpty() || photoPath.isEmpty() || govIdPath.isEmpty()) {
            showError("Fill all fields and upload required documents!");
            return;
        }

        if (name.length() < 3) {
            showError("Name must be at least 3 characters!");
            return;
        }

        if (!isValidPhone(phone)) {
            showError("Phone must be exactly 10 digits!");
            return;
        }

        if (!isValidEmail(email)) {
            showError("Invalid email format!");
            return;
        }

        if (!isValidGovID(govId)) {
            showError("Aadhaar must be 12 digits or PAN must be in format (XXXXX0000X)!");
            return;
        }

        String business;
        if (businessDropdown.getSelectedItem().equals("Other")) {
            business = otherField.getText().trim();
            if (business.isEmpty()) {
                showError("Please specify business type!");
                return;
            }
        } else {
            business = (String) businessDropdown.getSelectedItem();
        }

        Connection conn = null;
        PreparedStatement ps = null;
        Statement stmt = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            if (conn == null) {
                showError("Failed to connect to database!");
                return;
            }

            String prevHash = "000000";

            stmt = conn.createStatement();
            rs = stmt.executeQuery("SELECT curr_hash FROM vendors ORDER BY id DESC LIMIT 1");

            if (rs.next())
                prevHash = rs.getString("curr_hash");

            String timestamp = LocalDateTime.now().toString();
            String expiryDate = LocalDate.now().plusYears(1).toString();

            String data = name + phone + business + zone + govId + location + timestamp;
            System.out.println("[DEBUG][REGISTER] prevHash=" + prevHash);
            System.out.println("[DEBUG][REGISTER] data=" + data);

            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest((prevHash + data).getBytes("UTF-8"));

            StringBuilder currHash = new StringBuilder();

            for (byte b : hashBytes)
                currHash.append(String.format("%02x", b));

            ps = conn.prepareStatement(
                    "INSERT INTO vendors(name,phone,email,business_type,street,zone,status,expiry_date,gov_id,photo_path,gov_id_path,prev_hash,curr_hash,created_at) VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)"
            );

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, email);
            ps.setString(4, business);
            ps.setString(5, location);
            ps.setString(6, zone);
            ps.setString(7, "Pending");
            ps.setString(8, expiryDate);
            ps.setString(9, govId);
            ps.setString(10, photoPath);
            ps.setString(11, govIdPath);
            ps.setString(12, prevHash);
            ps.setString(13, currHash.toString());
            ps.setString(14, timestamp);

            ps.executeUpdate();

            showSuccess("Registration Successful!");
            clearForm(nameField, phoneField, emailField, otherField, locationField, govField);

        } catch (SQLException ex) {
            showError("Database Error: " + ex.getMessage());
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void clearForm(JTextField... fields) {
        for (JTextField field : fields) {
            field.setText("");
        }
        photoPath = "";
        govIdPath = "";
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new RegisterPage());
    }
}