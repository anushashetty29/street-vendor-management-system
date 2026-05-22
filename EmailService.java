import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.io.File;

public class EmailService {

    // Email configuration (Static for session)
    private static String senderEmail = ""; 
    private static String senderPassword = ""; 
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";

    // Last error message for front-end display
    private static String lastErrorMessage = "";

    public static String getLastErrorMessage() {
        return lastErrorMessage;
    }

    /**
     * Set dynamic credentials from Admin dashboard
     */
    public static void setCredentials(String email, String password) {
        senderEmail = email;
        senderPassword = password;
    }

    public static boolean areCredentialsSet() {
        return senderEmail != null && !senderEmail.isEmpty() && 
               senderPassword != null && !senderPassword.isEmpty();
    }

    /**
     * Sends an email with an attachment (certificate)
     */
    public static boolean sendCertificateEmail(String recipientEmail, String vendorName, 
                                               String certificatePath, String certificateName, String expiryDate) {
        lastErrorMessage = "";
        if (!areCredentialsSet()) {
            lastErrorMessage = "Email credentials not set!";
            System.err.println(lastErrorMessage);
            return false;
        }

        try {
            // Check if file exists
            File certFile = new File(certificatePath);
            if (!certFile.exists()) {
                lastErrorMessage = "Certificate file not found: " + certificatePath;
                System.err.println(lastErrorMessage);
                return false;
            }

            // Setup properties
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
            props.put("mail.debug", "true"); // Enable session debugging

            // Create session
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });

            // Create message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Your Street Vendor Certificate");

            // Create email body
            String emailBody = "Dear " + vendorName + ",\n\n" +
                    "Your vendor certificate has been successfully generated and is attached to this email.\n\n" +
                    "Certificate Details:\n" +
                    "- Certificate Name: " + certificateName + "\n" +
                    "- Generated on: " + java.time.LocalDate.now() + "\n" +
                    "- License Expiry Date: " + expiryDate + "\n\n" +
                    "The password to open the PDF is your registered phone number.\n\n" +
                    "Please keep this certificate safe for your records.\n\n" +
                    "Best regards,\n" +
                    "Municipal Corporation - Street Vendor Management System";

            // Create multipart message
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(emailBody);

            MimeBodyPart attachmentPart = new MimeBodyPart();
            attachmentPart.attachFile(certificatePath);
            attachmentPart.setFileName(certificateName);

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);
            multipart.addBodyPart(attachmentPart);

            message.setContent(multipart);

            // Send message
            Transport.send(message);
            System.out.println("Certificate email sent successfully to: " + recipientEmail);
            return true;

        } catch (MessagingException e) {
            handleException(e);
            return false;
        } catch (Exception e) {
            handleException(e);
            return false;
        }
    }

    private static void handleException(Exception e) {
        lastErrorMessage = e.getMessage();
        if (lastErrorMessage == null || lastErrorMessage.isEmpty()) {
            lastErrorMessage = e.toString();
        }
        System.err.println("Error sending email: " + lastErrorMessage);
        e.printStackTrace();
        
        if (lastErrorMessage.contains("authentication failed") || lastErrorMessage.contains("535")) {
            lastErrorMessage = "Authentication Failed: Check your email and App Password. " +
                               "\nMake sure 'App Passwords' are enabled in your Google Account settings.";
        } else if (lastErrorMessage.contains("Connection refused") || lastErrorMessage.contains("Timeout")) {
            lastErrorMessage = "Network Error: Could not connect to Gmail. Check your internet connection.";
        }
    }

    /**
     * Sends a license expiry notification email
     */
    public static boolean sendExpiryNotification(String recipientEmail, String vendorName, 
                                                  String expiryDate, long daysLeft) {
        try {
            // Setup properties
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.starttls.required", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            // Create session
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });

            // Create message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(senderEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            
            String subject;
            String emailBody;
            
            if (daysLeft < 0) {
                subject = "⚠️ Your License Has Expired";
                emailBody = "Dear " + vendorName + ",\n\n" +
                        "⚠️  URGENT: Your vendor license has EXPIRED!\n\n" +
                        "License Expiry Date: " + expiryDate + "\n" +
                        "Days Since Expiry: " + Math.abs(daysLeft) + " days\n\n" +
                        "Please contact the Municipal Corporation immediately to renew your license.\n\n" +
                        "Action Required: Renewal of License\n" +
                        "Contact: Municipal Corporation Office\n\n" +
                        "Best regards,\n" +
                        "Municipal Corporation - Street Vendor Management System";
            } else {
                subject = "⚠️ Your License Expiry Reminder";
                emailBody = "Dear " + vendorName + ",\n\n" +
                        "📌 REMINDER: Your vendor license is expiring soon!\n\n" +
                        "License Expiry Date: " + expiryDate + "\n" +
                        "Days Remaining: " + daysLeft + " days\n\n" +
                        "Please renew your license before the expiry date to continue operations.\n\n" +
                        "Steps to renew:\n" +
                        "1. Log in to the vendor portal\n" +
                        "2. Navigate to License Renewal section\n" +
                        "3. Submit renewal application\n\n" +
                        "Contact: Municipal Corporation Office\n\n" +
                        "Best regards,\n" +
                        "Municipal Corporation - Street Vendor Management System";
            }
            
            message.setSubject(subject);

            // Create multipart message
            MimeBodyPart textPart = new MimeBodyPart();
            textPart.setText(emailBody);

            Multipart multipart = new MimeMultipart();
            multipart.addBodyPart(textPart);

            message.setContent(multipart);

            // Send message
            Transport.send(message);
            System.out.println("Expiry notification email sent to: " + recipientEmail);
            return true;

        } catch (Exception e) {
            System.err.println("Error sending expiry notification: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Configure email credentials (call this before use)
     */
    public static void configureEmailCredentials(String email, String password) {
        try {
            // This would typically be saved to a config file
            // For now, you need to edit SENDER_EMAIL and SENDER_PASSWORD constants
            System.out.println("To configure email: Edit EmailService.java constants");
        } catch (Exception e) {
            System.err.println("Error configuring email: " + e.getMessage());
        }
    }

    /**
     * Test email connection
     */
    public static boolean testEmailConnection() {
        try {
            Properties props = new Properties();
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(senderEmail, senderPassword);
                }
            });
            
            session.getTransport("smtp").connect();
            System.out.println("Email connection successful!");
            return true;
        } catch (Exception e) {
            System.err.println("Email connection failed: " + e.getMessage());
            return false;
        }
    }
}
