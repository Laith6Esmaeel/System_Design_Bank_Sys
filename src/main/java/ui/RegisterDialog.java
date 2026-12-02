package ui;

import model.user.Role;
import service.AuthService;

import javax.swing.*;
import java.awt.*;

public class RegisterDialog extends JDialog {
    private AuthService authService;
    private boolean succeeded = false;

    public RegisterDialog(Frame parent, AuthService authService) {
        super(parent, "New User Registration", true);
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setSize(350, 300);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // 1. Username
        gbc.gridx = 0; gbc.gridy = 0;
        add(new JLabel("Username:"), gbc);

        gbc.gridx = 1;
        JTextField userField = new JTextField(15);
        add(userField, gbc);

        // 2. Password
        gbc.gridx = 0; gbc.gridy = 1;
        add(new JLabel("Password:"), gbc);

        gbc.gridx = 1;
        JPasswordField passField = new JPasswordField(15);
        add(passField, gbc);

        // 3. Role Selection
        gbc.gridx = 0; gbc.gridy = 2;
        add(new JLabel("Role:"), gbc);

        gbc.gridx = 1;
        // نسمح للمستخدم باختيار دوره (لأغراض المشروع التعليمي)
        JComboBox<Role> roleBox = new JComboBox<>(Role.values());
        add(roleBox, gbc);

        // 4. Buttons
        JPanel btnPanel = new JPanel();
        JButton regBtn = new JButton("Register ✅");
        JButton cancelBtn = new JButton("Cancel ❌");

        regBtn.setBackground(new Color(60, 179, 113)); // Green
        regBtn.setForeground(Color.WHITE);

        btnPanel.add(regBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        add(btnPanel, gbc);

        // --- Logic ---

        regBtn.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            Role role = (Role) roleBox.getSelectedItem();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean success = authService.register(user, pass, role);
            if (success) {
                JOptionPane.showMessageDialog(this, "Registration Successful! Please Login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                succeeded = true;
                dispose(); // إغلاق النافذة
            } else {
                JOptionPane.showMessageDialog(this, "Username already exists!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> dispose());
    }

    public boolean isSucceeded() { return succeeded; }
}
