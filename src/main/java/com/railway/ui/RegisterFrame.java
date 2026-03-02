package com.railway.ui;

import com.railway.dao.UserDAO;
import com.railway.model.User;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField, confirmField;
    private JComboBox<String> roleCombo;
    private JButton registerBtn, backBtn;
    private UserDAO userDAO;
    private LoginFrame loginFrame;

    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        this.userDAO = new UserDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("📝 New User Registration");
        setSize(400, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));
        getContentPane().setBackground(new Color(240, 255, 240));

        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 15));
        formPanel.setBackground(new Color(240, 255, 240));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Confirm Password:"));
        confirmField = new JPasswordField();
        formPanel.add(confirmField);

        formPanel.add(new JLabel("Role:"));
        roleCombo = new JComboBox<>(new String[]{"User", "Admin"});
        formPanel.add(roleCombo);

        formPanel.add(new JLabel(""));
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        registerBtn = new JButton("✅ Register");
        backBtn = new JButton("🔙 Back to Login");
        btnPanel.add(registerBtn);
        btnPanel.add(backBtn);
        formPanel.add(btnPanel);

        add(formPanel, BorderLayout.CENTER);

        registerBtn.addActionListener(e -> performRegister());
        backBtn.addActionListener(e -> this.dispose());
    }

    private void performRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (password.length() < 6) {
            JOptionPane.showMessageDialog(this, "Password must be at least 6 characters", "Weak Password", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (userDAO.usernameExists(username)) {
            JOptionPane.showMessageDialog(this, "Username already exists", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        User newUser = new User(username, password, role);
        if (userDAO.register(newUser)) {
            JOptionPane.showMessageDialog(this, "✅ Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Registration failed", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}