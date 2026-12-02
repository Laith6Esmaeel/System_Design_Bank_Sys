package ui;

import model.user.User;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private AuthService authService;

    public LoginFrame() {
        authService = AuthService.getInstance();
        initUI();
    }

    private void initUI() {
        setTitle("Bank System - Login");
        setSize(400, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(245, 245, 250));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Title
        JLabel titleLbl = new JLabel("Welcome Back");
        titleLbl.setFont(new Font("Arial", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLbl, gbc);

        // Username
        gbc.gridwidth = 1; gbc.gridy = 1;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        JTextField userField = new JTextField(15);
        panel.add(userField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 2;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        JPasswordField passField = new JPasswordField(15);
        panel.add(passField, gbc);

        // Login Button
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton loginBtn = new JButton("Login 🔒");
        loginBtn.setBackground(new Color(70, 130, 180));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setPreferredSize(new Dimension(120, 35));
        panel.add(loginBtn, gbc);

        gbc.gridy = 4;
        JButton registerBtn = new JButton("Create New Account ✨");
        registerBtn.setBorderPainted(false);
        registerBtn.setContentAreaFilled(false);
        registerBtn.setForeground(new Color(0, 100, 0)); // Dark Green
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.add(registerBtn, gbc);

        // Hint


        add(panel);

        // --- Logic ---

        loginBtn.addActionListener(e -> {
            String u = userField.getText();
            String p = new String(passField.getPassword());
            User loggedInUser = authService.login(u, p);

            if (loggedInUser != null) {
                dispose();
                new MainFrame(loggedInUser).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        registerBtn.addActionListener(e -> {
            RegisterDialog regDialog = new RegisterDialog(this, authService);
            regDialog.setVisible(true);
        });

        getRootPane().setDefaultButton(loginBtn);
    }
}
