package com.railway.ui;

import com.railway.model.User;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {
    private User currentUser;
    private JPanel mainPanel;
    private JLabel welcomeLabel, roleLabel;

    public DashboardFrame(User user) {
        this.currentUser = user;
        initComponents();
        updateUIForRole();
    }

    private void initComponents() {
        setTitle("🚂 Railway Ticket Booking System");
        setSize(500, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        
        // === Header with Gradient ===
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(new Color(0, 102, 204));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel appTitle = new JLabel("🚂 Railway Ticket Booking System");
        appTitle.setFont(new Font("Arial", Font.BOLD, 22));
        appTitle.setForeground(Color.WHITE);
        headerPanel.add(appTitle, BorderLayout.WEST);
        
        welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername());
        welcomeLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        welcomeLabel.setForeground(new Color(200, 230, 255));
        roleLabel = new JLabel("[" + currentUser.getRole() + "]");
        roleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        roleLabel.setForeground(Color.YELLOW);
        
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        welcomePanel.setOpaque(false);
        welcomePanel.add(welcomeLabel);
        welcomePanel.add(roleLabel);
        headerPanel.add(welcomePanel, BorderLayout.EAST);
        
        add(headerPanel, BorderLayout.NORTH);

        // === Main Content Panel ===
        mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(245, 245, 245));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 40, 25, 40));
        
        add(mainPanel, BorderLayout.CENTER);

        // === Footer ===
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(50, 50, 50));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        
        JLabel footerLabel = new JLabel("© 2024 Railway System | MITS Project | Syed Abuzar");
        footerLabel.setForeground(Color.LIGHT_GRAY);
        footerLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        footerPanel.add(footerLabel);
        
        add(footerPanel, BorderLayout.SOUTH);
    }

    private void updateUIForRole() {
        mainPanel.removeAll();
        
        // === Section Title ===
        JLabel sectionTitle = new JLabel("📋 Available Services");
        sectionTitle.setFont(new Font("Arial", Font.BOLD, 18));
        sectionTitle.setForeground(new Color(0, 102, 204));
        sectionTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(sectionTitle);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 25)));

        // === Common Buttons (All Users) ===
        addButton("🎫 Book New Ticket", e -> {
            setVisible(false);
            new TrainSearchFrame(this).setVisible(true);
        });
        
        addButton("🎫 View Ticket / History", e -> {
            setVisible(false);
            new ViewTicketFrame(this).setVisible(true);
        });

        // === Admin-Only Features ===
        if ("Admin".equals(currentUser.getRole())) {
            mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
            JLabel adminTitle = new JLabel("🔧 Admin Panel");
            adminTitle.setFont(new Font("Arial", Font.BOLD, 16));
            adminTitle.setForeground(new Color(231, 76, 60));
            adminTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
            mainPanel.add(adminTitle);
            mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));
            
            addButton("🛠️ Add New Train", e -> {
                setVisible(false);
                new AddTrainFrame(this).setVisible(true);
            });
            
            addButton("🔄 Cancel Booking", e -> {
                setVisible(false);
                new CancellationFrame(this).setVisible(true);
            });
            
            addButton("📊 View Reports", e -> {
                setVisible(false);
                new AdminReportsFrame(this).setVisible(true);
            });
        }

        // === Logout & Exit ===
        mainPanel.add(Box.createVerticalGlue());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));
        
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setOpaque(false);
        
        JButton logoutBtn = new JButton("🔓 Logout");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 13));
        logoutBtn.setPreferredSize(new Dimension(120, 35));
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                new LoginFrame().setVisible(true);
            }
        });
        
        JButton exitBtn = new JButton("❌ Exit Application");
        exitBtn.setFont(new Font("Arial", Font.BOLD, 13));
        exitBtn.setPreferredSize(new Dimension(180, 35));
        exitBtn.setBackground(new Color(231, 76, 60));
        exitBtn.setForeground(Color.WHITE);
        exitBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Exit the application?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) System.exit(0);
        });
        
        bottomPanel.add(logoutBtn);
        bottomPanel.add(exitBtn);
        mainPanel.add(bottomPanel);
        
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    // Helper: Create styled button
    private void addButton(String text, java.awt.event.ActionListener action) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(400, 45));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBackground(Color.WHITE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15)
        ));
        btn.addActionListener(action);
        
        // Hover effect (optional polish)
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(new Color(240, 248, 255));
                btn.setBorder(BorderFactory.createLineBorder(new Color(0, 102, 204), 2));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(Color.WHITE);
                btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                    BorderFactory.createEmptyBorder(10, 15, 10, 15)
                ));
            }
        });
        
        mainPanel.add(btn);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 12)));
    }

    // === MAIN METHOD ===
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {}
            // For direct testing (bypass login) - remove in production:
            // new DashboardFrame(new User(1, "admin", "Admin")).setVisible(true);
            
            // Proper flow: Start with login
            new LoginFrame().setVisible(true);
        });
    }
}