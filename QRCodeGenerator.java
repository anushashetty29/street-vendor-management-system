import javax.swing.*;
import java.awt.*;
import java.awt.Desktop;
import java.sql.*;
import java.io.*;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;

public class QRCodeGenerator {

    QRCodeGenerator() {

        JFrame frame = new JFrame("Generate Vendor Certificate");
        frame.setSize(450,400);
        frame.setLayout(null);

        JLabel title = new JLabel("Vendor Certificate Generator");
        title.setBounds(90,20,250,30);

        JLabel idLabel = new JLabel("Enter Vendor ID:");
        idLabel.setBounds(50,80,120,30);

        JTextField idField = new JTextField();
        idField.setBounds(180,80,150,30);

        JButton previewBtn = new JButton("View Details");
        previewBtn.setBounds(140,150,150,40);

        frame.add(title);
        frame.add(idLabel);
        frame.add(idField);
        frame.add(previewBtn);

        final String[] vendorData = new String[10];

        previewBtn.addActionListener(e->{

            // Load credentials from config file if they exist
            if (!EmailService.areCredentialsSet()) {
                EmailConfig.loadCredentials();
            }

            // If still not set, ask the user
            if (!EmailService.areCredentialsSet()) {
                JPanel setupPanel = new JPanel(new GridLayout(3, 2, 10, 10));
                JTextField emailInput = new JTextField();
                JPasswordField passInput = new JPasswordField();
                
                setupPanel.add(new JLabel("Admin Sender Email:"));
                setupPanel.add(emailInput);
                setupPanel.add(new JLabel("Gmail App Password:"));
                setupPanel.add(passInput);
                setupPanel.add(new JLabel("Note: Use Gmail 'App Password', not regular password."));

                int result = JOptionPane.showConfirmDialog(frame, setupPanel, 
                    "One-Time Email Account Setup", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                
                if (result == JOptionPane.OK_OPTION) {
                    String email = emailInput.getText().trim();
                    String password = new String(passInput.getPassword());
                    if (email.isEmpty() || password.isEmpty()) {
                        JOptionPane.showMessageDialog(frame, "Email and password cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    EmailService.setCredentials(email, password);
                    EmailConfig.saveCredentials(email, password); // Save for future use
                } else {
                    return; // Don't proceed without credentials
                }
            }

            Connection conn = null;
            try{

                conn = DBConnection.getConnection();

                PreparedStatement ps = conn.prepareStatement(
                        "SELECT * FROM vendors WHERE id=?");

                ps.setString(1,idField.getText());

                ResultSet rs = ps.executeQuery();

                if(rs.next()){

                    vendorData[0] = rs.getString("id");
                    vendorData[1] = rs.getString("name");
                    vendorData[2] = rs.getString("zone");
                    vendorData[3] = rs.getString("business_type");
                    vendorData[4] = rs.getString("status");
                    vendorData[5] = rs.getString("expiry_date");
                    vendorData[6] = rs.getString("curr_hash");
                    vendorData[7] = rs.getString("photo_path");
                    vendorData[8] = rs.getString("phone");
                    vendorData[9] = rs.getString("email");

                    // Validate email before showing preview
                    if(!isValidEmail(vendorData[9])) {
                        JOptionPane.showMessageDialog(frame,
                            "Invalid Email Address!\n\nVendor email: " + vendorData[9] + "\n\n" +
                            "Please update the vendor's email address before generating certificate.",
                            "Email Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    // Show Preview Dialog
                    showPreviewDialog(vendorData, frame);

                } else {
                    JOptionPane.showMessageDialog(frame,"Vendor not found!","Error",JOptionPane.ERROR_MESSAGE);
                }

            }
            catch(Exception ex)
            {
                ex.printStackTrace();
            }
            finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (Exception e2) {
                        e2.printStackTrace();
                    }
                }
            }

        });

        frame.setVisible(true);
    }

    private void showPreviewDialog(String[] vendorData, JFrame parentFrame) {
        JFrame previewFrame = new JFrame("Certificate Preview - VND-00" + vendorData[0]);
        previewFrame.setSize(550, 720);
        previewFrame.setLayout(null);
        previewFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Header
        JLabel headerLabel = new JLabel("VENDOR DETAILS - Certificate Preview");
        headerLabel.setBounds(20, 15, 500, 30);
        headerLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 16));
        headerLabel.setForeground(new Color(25, 55, 95));

        previewFrame.add(headerLabel);

        // Photo Panel
        JPanel photoPanel = new JPanel();
        photoPanel.setBounds(20, 50, 150, 150);
        photoPanel.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 2));
        photoPanel.setBackground(new Color(245, 248, 255));
        previewFrame.add(photoPanel);

        try {
            if (vendorData[7] != null && !vendorData[7].isEmpty()) {
                ImageIcon imageIcon = new ImageIcon(vendorData[7]);
                java.awt.Image scaledImage = imageIcon.getImage().getScaledInstance(146, 146, java.awt.Image.SCALE_SMOOTH);
                JLabel photoLabel = new JLabel(new ImageIcon(scaledImage));
                photoPanel.add(photoLabel);
            } else {
                JLabel noPhotoLabel = new JLabel("No Photo");
                noPhotoLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.ITALIC, 12));
                noPhotoLabel.setForeground(new Color(100, 100, 100));
                photoPanel.add(noPhotoLabel);
            }
        } catch (Exception e) {
            JLabel errorLabel = new JLabel("Photo Error");
            errorLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.ITALIC, 12));
            photoPanel.add(errorLabel);
        }

        // Details Panel
        JPanel detailsPanel = new JPanel();
        detailsPanel.setBounds(180, 50, 340, 190);
        detailsPanel.setLayout(null);
        detailsPanel.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 1));
        detailsPanel.setBackground(new Color(240, 248, 255));

        int yPos = 10;
        java.awt.Font labelFont = new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11);
        java.awt.Font valueFont = new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 10);

        JLabel vendorIdLabel = new JLabel("Vendor ID:");
        vendorIdLabel.setBounds(10, yPos, 80, 18);
        vendorIdLabel.setFont(labelFont);
        detailsPanel.add(vendorIdLabel);
        JLabel vendorIdValue = new JLabel("VND-00" + vendorData[0]);
        vendorIdValue.setBounds(150, yPos, 150, 18);
        vendorIdValue.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 10));
        vendorIdValue.setForeground(new Color(41, 128, 185));
        detailsPanel.add(vendorIdValue);

        yPos += 22;
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(10, yPos, 80, 18);
        nameLabel.setFont(labelFont);
        detailsPanel.add(nameLabel);
        JLabel nameValue = new JLabel(vendorData[1]);
        nameValue.setBounds(150, yPos, 170, 18);
        nameValue.setFont(valueFont);
        detailsPanel.add(nameValue);

        yPos += 22;
        JLabel phoneLabel = new JLabel("Phone:");
        phoneLabel.setBounds(10, yPos, 80, 18);
        phoneLabel.setFont(labelFont);
        detailsPanel.add(phoneLabel);
        JLabel phoneValue = new JLabel(vendorData[8]);
        phoneValue.setBounds(150, yPos, 170, 18);
        phoneValue.setFont(valueFont);
        detailsPanel.add(phoneValue);

        yPos += 22;
        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(10, yPos, 80, 18);
        emailLabel.setFont(labelFont);
        detailsPanel.add(emailLabel);
        JLabel emailValue = new JLabel(vendorData[9]);
        emailValue.setBounds(150, yPos, 170, 18);
        emailValue.setFont(valueFont);
        emailValue.setForeground(new Color(41, 128, 185));
        detailsPanel.add(emailValue);

        previewFrame.add(detailsPanel);

        // Info Box
        JPanel infoBox = new JPanel();
        infoBox.setBounds(20, 250, 500, 140);
        infoBox.setLayout(null);
        infoBox.setBorder(BorderFactory.createLineBorder(new Color(41, 128, 185), 2));
        infoBox.setBackground(new Color(230, 242, 255));

        JLabel infoTitle = new JLabel("Business Information");
        infoTitle.setBounds(15, 8, 200, 20);
        infoTitle.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        infoTitle.setForeground(new Color(25, 55, 95));
        infoBox.add(infoTitle);

        yPos = 35;
        JLabel zoneLabel = new JLabel("Zone:");
        zoneLabel.setBounds(20, yPos, 80, 20);
        zoneLabel.setFont(labelFont);
        infoBox.add(zoneLabel);
        JLabel zoneValue = new JLabel(vendorData[2]);
        zoneValue.setBounds(150, yPos, 150, 20);
        zoneValue.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        zoneValue.setForeground(new Color(25, 55, 95));
        infoBox.add(zoneValue);

        yPos += 28;
        JLabel businessLabel = new JLabel("Business Type:");
        businessLabel.setBounds(20, yPos, 120, 20);
        businessLabel.setFont(labelFont);
        infoBox.add(businessLabel);
        JLabel businessValue = new JLabel(vendorData[3]);
        businessValue.setBounds(150, yPos, 150, 20);
        businessValue.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        businessValue.setForeground(new Color(25, 55, 95));
        infoBox.add(businessValue);

        yPos += 28;
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setBounds(20, yPos, 80, 20);
        statusLabel.setFont(labelFont);
        infoBox.add(statusLabel);
        JLabel statusValue = new JLabel(vendorData[4].toUpperCase());
        statusValue.setBounds(150, yPos, 150, 20);
        statusValue.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 11));
        Color statusColor = "Approved".equals(vendorData[4]) ? new Color(40, 167, 69) : 
                            "Rejected".equals(vendorData[4]) ? new Color(220, 53, 69) : 
                            new Color(41, 128, 185);
        statusValue.setForeground(statusColor);
        infoBox.add(statusValue);

        yPos += 28;
        JLabel expiryLabel = new JLabel("Valid Until:");
        expiryLabel.setBounds(20, yPos, 100, 20);
        expiryLabel.setFont(labelFont);
        infoBox.add(expiryLabel);
        JLabel expiryValue = new JLabel(vendorData[5]);
        expiryValue.setBounds(150, yPos, 150, 20);
        expiryValue.setFont(valueFont);
        infoBox.add(expiryValue);

        previewFrame.add(infoBox);

        // Hash Info
        JPanel hashBox = new JPanel();
        hashBox.setBounds(20, 400, 500, 60);
        hashBox.setLayout(null);
        hashBox.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200), 1));
        hashBox.setBackground(new Color(248, 252, 255));

        JLabel hashTitleLabel = new JLabel("Security Hash (SHA-256):");
        hashTitleLabel.setBounds(10, 8, 200, 15);
        hashTitleLabel.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 10));
        hashBox.add(hashTitleLabel);

        JLabel hashValueLabel = new JLabel(vendorData[6]);
        hashValueLabel.setBounds(10, 26, 480, 28);
        hashValueLabel.setFont(new java.awt.Font("Courier", java.awt.Font.PLAIN, 9));
        hashValueLabel.setForeground(new Color(60, 60, 80));
        hashBox.add(hashValueLabel);

        previewFrame.add(hashBox);

        // Buttons
        JButton generateBtn = new JButton("Generate Certificate");
        generateBtn.setBounds(80, 475, 180, 40);
        generateBtn.setBackground(new Color(41, 128, 185));
        generateBtn.setForeground(Color.WHITE);
        generateBtn.setFont(new java.awt.Font("SansSerif", java.awt.Font.BOLD, 12));
        previewFrame.add(generateBtn);

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.setBounds(280, 475, 180, 40);
        cancelBtn.setBackground(new Color(220, 220, 220));
        cancelBtn.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 12));
        previewFrame.add(cancelBtn);

        generateBtn.addActionListener(e -> {
            previewFrame.dispose();
            generateCertificatePDF(vendorData, parentFrame);
        });

        cancelBtn.addActionListener(e -> previewFrame.dispose());

        previewFrame.setVisible(true);
    }

    private void generateCertificatePDF(String[] vendorData, JFrame parentFrame) {
        try {
            JFileChooser fc = new JFileChooser();
            fc.setSelectedFile(new File("VendorCertificate_" + vendorData[0] + ".pdf"));

            if (fc.showSaveDialog(parentFrame) != JFileChooser.APPROVE_OPTION)
                return;

            String path = fc.getSelectedFile().getAbsolutePath();

            if (!path.endsWith(".pdf"))
                path += ".pdf";

            Document doc = new Document(PageSize.A4);
            PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(path));

            // Set PDF Password (Owner Password and User Password)
            // User Password = Vendor Phone Number (vendorData[8])
            String userPassword = (vendorData[8] != null && !vendorData[8].isEmpty()) ? vendorData[8] : "password";
            writer.setEncryption(userPassword.getBytes(), "admin123".getBytes(), 
                                 PdfWriter.ALLOW_PRINTING, PdfWriter.ENCRYPTION_AES_128);

            doc.open();

            PdfContentByte cb = writer.getDirectContent();

            // White background
            cb.setColorFill(BaseColor.WHITE);
            cb.rectangle(0, 0, 595, 842);
            cb.fill();

            // Dark blue sidebar
            cb.setColorFill(new BaseColor(25, 55, 95));
            cb.rectangle(0, 0, 165, 842);
            cb.fill();

            // Blue accent line
            cb.setColorFill(new BaseColor(41, 128, 185));
            cb.rectangle(0, 0, 6, 842);
            cb.fill();

            // Sidebar border
            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.setLineWidth(1);
            cb.moveTo(165, 0);
            cb.lineTo(165, 842);
            cb.stroke();

            // Photo frame
            cb.setColorFill(new BaseColor(245, 248, 255));
            cb.rectangle(30, 680, 105, 130);
            cb.fill();

            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.setLineWidth(2);
            cb.rectangle(30, 680, 105, 130);
            cb.stroke();

            // ADD PHOTO
            try {
                if (vendorData[7] != null && !vendorData[7].isEmpty()) {
                    com.itextpdf.text.Image photo = com.itextpdf.text.Image.getInstance(vendorData[7]);
                    photo.scaleAbsolute(103, 128);
                    photo.setAbsolutePosition(31, 681);
                    cb.addImage(photo);
                }
            } catch (Exception ex) {}

            // Vendor ID
            com.itextpdf.text.Font sideIdFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 14, com.itextpdf.text.Font.BOLD, new BaseColor(41, 128, 185));
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("VND-00" + vendorData[0], sideIdFont), 82, 650, 0);

            // Status badge
            BaseColor statusColor = "Approved".equals(vendorData[4]) ?
                    new BaseColor(40, 167, 69) :
                    "Rejected".equals(vendorData[4]) ?
                    new BaseColor(220, 53, 69) :
                    new BaseColor(41, 128, 185);

            cb.setColorFill(statusColor);
            cb.roundRectangle(25, 625, 110, 24, 5);
            cb.fill();

            com.itextpdf.text.Font statusFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 11, com.itextpdf.text.Font.BOLD, BaseColor.WHITE);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(vendorData[4].toUpperCase(), statusFont), 80, 634, 0);

            // Sidebar info
            com.itextpdf.text.Font sideLabel = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7, com.itextpdf.text.Font.BOLD, new BaseColor(180, 180, 200));
            com.itextpdf.text.Font sideValue = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.BOLD, new BaseColor(41, 128, 185));

            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("ZONE", sideLabel), 82, 600, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(vendorData[2], sideValue), 82, 585, 0);

            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.setLineWidth(1);
            cb.moveTo(25, 577);
            cb.lineTo(145, 577);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("BUSINESS", sideLabel), 82, 560, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(vendorData[3], sideValue), 82, 545, 0);

            cb.moveTo(25, 537);
            cb.lineTo(145, 537);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("VALID UNTIL", sideLabel), 82, 520, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(vendorData[5], sideValue), 82, 505, 0);

            cb.moveTo(25, 497);
            cb.lineTo(145, 497);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("ISSUE DATE", sideLabel), 82, 480, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(java.time.LocalDate.now().toString(), sideValue), 82, 465, 0);

            // Right side - Certificate content
            cb.setColorFill(new BaseColor(41, 128, 185));
            cb.rectangle(165, 800, 430, 2);
            cb.fill();

            com.itextpdf.text.Font mainTitle = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 26, com.itextpdf.text.Font.BOLD, new BaseColor(25, 55, 95));
            com.itextpdf.text.Font subTitle = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 26, com.itextpdf.text.Font.BOLD, new BaseColor(41, 128, 185));

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("STREET", mainTitle), 185, 770, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("CERTIFICATE", subTitle), 185, 740, 0);

            com.itextpdf.text.Font org = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.NORMAL, new BaseColor(100, 100, 120));
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("Municipal Corporation", org), 185, 720, 0);

            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.setLineWidth(1.5f);
            cb.moveTo(185, 715);
            cb.lineTo(550, 715);
            cb.stroke();

            com.itextpdf.text.Font certF = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 10, com.itextpdf.text.Font.ITALIC, new BaseColor(80, 80, 80));
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("This is to certify that", certF), 185, 695, 0);

            com.itextpdf.text.Font nameFont = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 24, com.itextpdf.text.Font.BOLD, new BaseColor(25, 55, 95));
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase(vendorData[1], nameFont), 185, 660, 0);

            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.setLineWidth(2);
            cb.moveTo(185, 650);
            cb.lineTo(550, 650);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("is a registered and verified street vendor.", certF), 185, 630, 0);

            // Info boxes
            cb.setColorFill(new BaseColor(230, 242, 255));
            cb.roundRectangle(185, 560, 170, 60, 5);
            cb.fill();

            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.setLineWidth(1.5f);
            cb.roundRectangle(185, 560, 170, 60, 5);
            cb.stroke();

            com.itextpdf.text.Font boxLabel = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8, com.itextpdf.text.Font.BOLD, new BaseColor(80, 110, 160));
            com.itextpdf.text.Font boxValue = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 12, com.itextpdf.text.Font.BOLD, new BaseColor(25, 55, 95));

            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("ALLOCATED ZONE", boxLabel), 270, 600, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(vendorData[2], boxValue), 270, 580, 0);

            cb.setColorFill(new BaseColor(230, 242, 255));
            cb.roundRectangle(365, 560, 170, 60, 5);
            cb.fill();

            cb.setColorStroke(new BaseColor(41, 128, 185));
            cb.roundRectangle(365, 560, 170, 60, 5);
            cb.stroke();

            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("BUSINESS TYPE", boxLabel), 450, 600, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase(vendorData[3], boxValue), 450, 580, 0);

            // Hash
            cb.setColorFill(new BaseColor(248, 252, 255));
            cb.roundRectangle(185, 510, 350, 35, 4);
            cb.fill();

            cb.setColorStroke(new BaseColor(220, 230, 245));
            cb.roundRectangle(185, 510, 350, 35, 4);
            cb.stroke();

            com.itextpdf.text.Font hashL = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7, com.itextpdf.text.Font.BOLD, new BaseColor(80, 100, 140));
            com.itextpdf.text.Font hashV = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.COURIER, 6, com.itextpdf.text.Font.NORMAL, new BaseColor(60, 60, 80));

            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase("SHA-256 HASH", hashL), 195, 530, 0);
            ColumnText.showTextAligned(cb, Element.ALIGN_LEFT,
                    new Phrase(vendorData[6], hashV), 195, 520, 0);

            // Signature
            cb.setColorStroke(new BaseColor(100, 100, 100));
            cb.setLineWidth(1);
            cb.moveTo(350, 140);
            cb.lineTo(540, 140);
            cb.stroke();

            com.itextpdf.text.Font sigF = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 9, com.itextpdf.text.Font.BOLD, new BaseColor(50, 50, 50));
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("Authorized Signatory", sigF), 445, 128, 0);

            com.itextpdf.text.Font authF = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 8, com.itextpdf.text.Font.NORMAL, new BaseColor(80, 80, 80));
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("Municipal Authority", authF), 445, 115, 0);

            // Bottom accent
            cb.setColorFill(new BaseColor(41, 128, 185));
            cb.rectangle(165, 0, 430, 3);
            cb.fill();

            com.itextpdf.text.Font footerF = new com.itextpdf.text.Font(com.itextpdf.text.Font.FontFamily.HELVETICA, 7, com.itextpdf.text.Font.NORMAL, new BaseColor(100, 100, 100));
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("Official Certificate | VND-00" + vendorData[0], footerF), 360, 10, 0);

            doc.close();

            JOptionPane.showMessageDialog(parentFrame, "Certificate Generated Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            // Send certificate via email
            String certificateName = "Vendor_Certificate_VND-00" + vendorData[0] + ".pdf";
            boolean emailSent = EmailService.sendCertificateEmail(
                vendorData[9], // recipient email
                vendorData[1], // vendor name
                path, // certificate file path
                certificateName, // certificate file name
                vendorData[5] // expiry date
            );

            if (emailSent) {
                JOptionPane.showMessageDialog(parentFrame, 
                    "Certificate has been sent to:\n" + vendorData[9], 
                    "Email Sent", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parentFrame, 
                    "Certificate generated but email sending failed.\n" +
                    "Error: " + EmailService.getLastErrorMessage() + "\n\n" +
                    "Certificate saved at: " + path, 
                    "Email Error", 
                    JOptionPane.WARNING_MESSAGE);
            }

            Desktop.getDesktop().open(new File(path));

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(parentFrame, "Error generating certificate: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return email.matches(emailRegex);
    }
}