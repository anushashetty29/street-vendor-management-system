# Email Configuration Guide for Street Vendor System

## Setup Instructions

### 1. Gmail Setup (Recommended)
Gmail has added security features that require an "App Password" for email clients. Follow these steps:

1. Go to: https://myaccount.google.com/security
2. Enable "2-Step Verification" (if not already enabled)
3. Go to: https://myaccount.google.com/apppasswords
4. Select "Mail" and "Windows Computer"
5. Google will generate a 16-character App Password
6. Copy this App Password (with spaces removed)

### 2. Configure EmailService.java

Edit the `EmailService.java` file and update these lines with your credentials:

```java
// Line 6-7
private static final String SENDER_EMAIL = "your-email@gmail.com";  // Your Gmail address
private static final String SENDER_PASSWORD = "your-app-password";  // 16-char app password (no spaces)
```

Example:
```java
private static final String SENDER_EMAIL = "streetvendor@gmail.com";
private static final String SENDER_PASSWORD = "abcdefghijklmnop";  // This is what Google gives you
```

### 3. Email Sending Features

#### Automatic Certificate Email
- When a certificate is generated in QRCodeGenerator
- Certificate PDF is automatically sent to vendor's email
- User gets confirmation message with recipient email

#### License Expiry Alerts (Manual)
Available in the Admin Dashboard → License Expiry Panel:

**Button Options:**
- **Send All Alerts**: Sends expiry notifications to all vendors
- **Send Selected Alert**: Select a vendor and send notification only to them
- **Refresh**: Refreshes the vendor list with latest expiry dates

### 4. Email Content Examples

**Certificate Email:**
```
Subject: Your Street Vendor Certificate

Dear [Vendor Name],

Your vendor certificate has been successfully generated and is attached to this email.

Certificate Details:
- Certificate Name: Vendor_Certificate_VND-001.pdf
- Generated on: [YYYY-MM-DD]

Please keep this certificate safe for your records.

Best regards,
Municipal Corporation - Street Vendor Management System
```

**Expiry Alert (Expiring Soon):**
```
Subject: ⚠️ Your License Expiry Reminder

Dear [Vendor Name],

📌 REMINDER: Your vendor license is expiring soon!

License Expiry Date: [YYYY-MM-DD]
Days Remaining: [X] days

Please renew your license before expiry.
```

**Expiry Alert (Expired):**
```
Subject: ⚠️ Your License Has Expired

Dear [Vendor Name],

⚠️  URGENT: Your vendor license has EXPIRED!

License Expiry Date: [YYYY-MM-DD]
Days Since Expiry: [X] days

Please contact Municipal Corporation immediately to renew your license.
```

### 5. Testing Email Connection

Add this code to test your email setup:

```java
// In AdminDashboard or any main class
if (EmailService.testEmailConnection()) {
    System.out.println("✓ Email configuration is correct!");
} else {
    System.out.println("✗ Email configuration failed. Check credentials.");
}
```

### 6. Troubleshooting

**Error: Authentication failed**
- Verify Gmail address is spelled correctly
- Verify App Password (not your login password)
- Make sure 2-Step Verification is enabled on Gmail

**Error: Socket exception or Connection timeout**
- Check internet connection
- Gmail SMTP settings might need updates
- Firewall may be blocking port 587

**Error: Invalid email format**
- Vendor email in database might be invalid
- Check vendor email in vendor records
- Email must be in format: name@domain.com

**No email received**
- Check spam/junk folder
- Verify recipient email address is correct
- Check that certificate was generated without errors

### 7. Using Other Email Providers

To use Microsoft Outlook, Yahoo, or other providers:

Update EmailService.java constants:

**For Outlook:**
```java
private static final String SMTP_HOST = "smtp-mail.outlook.com";
private static final String SMTP_PORT = "587";
```

**For Yahoo:**
```java
private static final String SMTP_HOST = "smtp.mail.yahoo.com";
private static final String SMTP_PORT = "587";
```

### 8. Database Requirement

Ensure your `vendors` table has the `email` column:
```sql
ALTER TABLE vendors ADD COLUMN email VARCHAR(100);
```

(This should already exist if you created the database with current DBConnection.java)

### 9. Security Notes

- ✓ Never commit EmailService.java with real credentials to version control
- ✓ Use App Passwords, not your actual login password
- ✓ Store production credentials in environment variables, not code
- ✓ Emails are sent via secure TLS 1.2 connection

---

**After setting up, recompile:**
```bash
javac -encoding UTF-8 -cp "libs/*" EmailService.java QRCodeGenerator.java LicenseExpiryPanel.java
```

**Ready to use email features!** 🎉
