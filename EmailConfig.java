import java.io.*;
import java.util.Base64;
import java.util.Properties;

public class EmailConfig {

    private static final String CONFIG_FILE = "email.config";
    private static final String SECRET_KEY = "aVerySecretKey"; // Simple key for obfuscation

    // Encrypt/Decrypt using a simple XOR cipher
    private static String xor(String input) {
        StringBuilder output = new StringBuilder();
        for (int i = 0; i < input.length(); i++) {
            output.append((char) (input.charAt(i) ^ SECRET_KEY.charAt(i % SECRET_KEY.length())));
        }
        return output.toString();
    }

    // Save credentials to the config file
    public static void saveCredentials(String email, String password) {
        Properties props = new Properties();
        props.setProperty("email", Base64.getEncoder().encodeToString(xor(email).getBytes()));
        props.setProperty("password", Base64.getEncoder().encodeToString(xor(password).getBytes()));

        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            props.store(output, "Email Configuration");
        } catch (IOException io) {
            io.printStackTrace();
        }
    }

    // Load credentials from the config file
    public static Properties getCredentials() {
        File configFile = new File(CONFIG_FILE);
        if (!configFile.exists()) {
            return null;
        }

        Properties props = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
            String email = xor(new String(Base64.getDecoder().decode(props.getProperty("email"))));
            String password = xor(new String(Base64.getDecoder().decode(props.getProperty("password"))));
            
            Properties credentials = new Properties();
            credentials.setProperty("email", email);
            credentials.setProperty("password", password);
            return credentials;
        } catch (IOException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static boolean loadCredentials() {
        File configFile = new File(CONFIG_FILE);
        if (!configFile.exists()) {
            return false;
        }

        Properties props = new Properties();
        try (InputStream input = new FileInputStream(CONFIG_FILE)) {
            props.load(input);
            String email = xor(new String(Base64.getDecoder().decode(props.getProperty("email"))));
            String password = xor(new String(Base64.getDecoder().decode(props.getProperty("password"))));
            
            EmailService.setCredentials(email, password);
            return true;
        } catch (IOException ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
