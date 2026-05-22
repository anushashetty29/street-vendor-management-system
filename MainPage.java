import javax.swing.*;
import java.awt.event.*;

public class MainPage {

    public static void main(String[] args) {

        DBConnection.createTables();
        JFrame frame = new JFrame("Street Vendor Registration System");
        frame.setSize(400, 400);
        frame.setLayout(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Street Vendor Registration System");
        title.setBounds(40, 30, 320, 30);

        JButton registerBtn = new JButton("Register Vendor");
        registerBtn.setBounds(100, 100, 200, 40);

        JButton adminLoginBtn = new JButton("Admin Login");
        adminLoginBtn.setBounds(100, 160, 200, 40);

        frame.add(title);
        frame.add(registerBtn);
        frame.add(adminLoginBtn);

        // Button Actions
        registerBtn.addActionListener(new ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                frame.setVisible(false);
                new RegisterPage();
            }
        });

        adminLoginBtn.addActionListener(new ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                frame.setVisible(false);
                new AdminLogin();
            }
        });

        frame.setVisible(true);
    }
}
