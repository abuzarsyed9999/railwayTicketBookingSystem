package com.railway.ui;

import com.railway.dao.TrainDAO;
import com.railway.model.Train;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

public class AddTrainFrame extends JFrame {
    private JTextField trainNoField, trainNameField, sourceField, destField;
    private JTextField depTimeField, arrTimeField;
    private JTextField acSeatsField, sleeperSeatsField, generalSeatsField;
    private JButton saveBtn, clearBtn, backBtn, exitBtn;
    private TrainDAO trainDAO;
    private DashboardFrame dashboard; // Reference to Main App

    public AddTrainFrame(DashboardFrame dashboard) {
        this.dashboard = dashboard;
        trainDAO = new TrainDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("🛠️ Admin Panel - Add Train");
        setSize(500, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridLayout(10, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        formPanel.add(new JLabel("Train Number:"));
        trainNoField = new JTextField();
        formPanel.add(trainNoField);

        formPanel.add(new JLabel("Train Name:"));
        trainNameField = new JTextField();
        formPanel.add(trainNameField);

        formPanel.add(new JLabel("Source Station:"));
        sourceField = new JTextField();
        formPanel.add(sourceField);

        formPanel.add(new JLabel("Destination Station:"));
        destField = new JTextField();
        formPanel.add(destField);

        formPanel.add(new JLabel("Departure Time (HH:mm:ss):"));
        depTimeField = new JTextField("10:00:00");
        formPanel.add(depTimeField);

        formPanel.add(new JLabel("Arrival Time (HH:mm:ss):"));
        arrTimeField = new JTextField("18:00:00");
        formPanel.add(arrTimeField);

        formPanel.add(new JLabel("AC Seats:"));
        acSeatsField = new JTextField("50");
        formPanel.add(acSeatsField);

        formPanel.add(new JLabel("Sleeper Seats:"));
        sleeperSeatsField = new JTextField("100");
        formPanel.add(sleeperSeatsField);

        formPanel.add(new JLabel("General Seats:"));
        generalSeatsField = new JTextField("150");
        formPanel.add(generalSeatsField);

        formPanel.add(new JLabel("")); 
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        
        saveBtn = new JButton("💾 Save Train");
        clearBtn = new JButton("🧹 Clear");
        backBtn = new JButton("🔙 Back to Home");
        exitBtn = new JButton("❌ Exit");

        btnPanel.add(saveBtn);
        btnPanel.add(clearBtn);
        btnPanel.add(backBtn);
        btnPanel.add(exitBtn);
        formPanel.add(btnPanel);

        add(formPanel, BorderLayout.CENTER);

        saveBtn.addActionListener(this::saveTrain);
        clearBtn.addActionListener(e -> clearFields());
        
        backBtn.addActionListener(e -> {
            this.dispose(); // Close Admin Frame
            if (dashboard != null) dashboard.setVisible(true); // Show Dashboard
        });

        exitBtn.addActionListener(e -> System.exit(0));
    }

    private void saveTrain(ActionEvent e) {
        if (trainNoField.getText().isEmpty() || trainNameField.getText().isEmpty() ||
            sourceField.getText().isEmpty() || destField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all required fields!", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Train train = new Train(
                trainNoField.getText().trim(), trainNameField.getText().trim(),
                sourceField.getText().trim(), destField.getText().trim(),
                depTimeField.getText().trim(), arrTimeField.getText().trim(),
                Integer.parseInt(acSeatsField.getText()),
                Integer.parseInt(sleeperSeatsField.getText()),
                Integer.parseInt(generalSeatsField.getText())
            );
            if (trainDAO.addTrain(train)) {
                JOptionPane.showMessageDialog(this, "✅ Train Added!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clearFields();
            } else {
                JOptionPane.showMessageDialog(this, "❌ Failed (Duplicate ID?)", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearFields() {
        trainNoField.setText(""); trainNameField.setText("");
        sourceField.setText(""); destField.setText("");
        acSeatsField.setText("50"); sleeperSeatsField.setText("100");
        generalSeatsField.setText("150");
    }

    // Remove main method, launched from Dashboard now
}