package com.railway.ui;

import com.railway.dao.BookingDAO;
import com.railway.dao.CancellationDAO; // We'll create this
import com.railway.model.Booking;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;

public class CancellationFrame extends JFrame {
    private JTextField pnrField, refundField;
    private JButton searchBtn, cancelBtn, backBtn, exitBtn;
    private JTextArea bookingInfoArea;
    private BookingDAO bookingDAO;
    private CancellationDAO cancellationDAO;
    private DashboardFrame dashboard;

    public CancellationFrame(DashboardFrame dashboard) {
        this.dashboard = dashboard;
        bookingDAO = new BookingDAO();
        cancellationDAO = new CancellationDAO(); // Create this DAO
        initComponents();
    }

    private void initComponents() {
        setTitle("🔄 Cancel Booking");
        setSize(600, 550);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(255, 245, 245));

        // === Search Panel ===
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        searchPanel.setBorder(BorderFactory.createTitledBorder("🔍 Find Booking"));
        searchPanel.setBackground(Color.WHITE);
        
        searchPanel.add(new JLabel("PNR:"));
        pnrField = new JTextField(15);
        searchBtn = new JButton("Search");
        searchPanel.add(pnrField);
        searchPanel.add(searchBtn);

        // === Booking Info ===
        bookingInfoArea = new JTextArea(10, 50);
        bookingInfoArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        bookingInfoArea.setEditable(false);
        bookingInfoArea.setBackground(new Color(255, 255, 224));
        JScrollPane scrollPane = new JScrollPane(bookingInfoArea);

        // === Refund & Actions ===
        JPanel actionPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        actionPanel.setBorder(BorderFactory.createTitledBorder("💰 Refund Details"));
        actionPanel.setBackground(Color.WHITE);
        
        actionPanel.add(new JLabel("Refund Amount:"));
        refundField = new JTextField("₹0.00");
        refundField.setEditable(false);
        actionPanel.add(refundField);
        
        cancelBtn = new JButton("❌ Cancel Booking");
        cancelBtn.setBackground(new Color(231, 76, 60));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setEnabled(false);
        actionPanel.add(new JLabel(""));
        actionPanel.add(cancelBtn);

        // === Buttons ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        backBtn = new JButton("🔙 Back");
        exitBtn = new JButton("❌ Exit");
        btnPanel.add(backBtn);
        btnPanel.add(exitBtn);

        // === Add to Frame ===
        add(searchPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(actionPanel, BorderLayout.EAST);
        add(btnPanel, BorderLayout.SOUTH);

        // === Actions ===
        searchBtn.addActionListener(e -> searchBooking());
        cancelBtn.addActionListener(this::processCancellation);
        backBtn.addActionListener(e -> { this.dispose(); if (dashboard != null) dashboard.setVisible(true); });
        exitBtn.addActionListener(e -> System.exit(0));
    }

    private void searchBooking() {
        String pnr = pnrField.getText().trim().toUpperCase();
        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter PNR", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Booking booking = bookingDAO.getBookingByPNR(pnr);
        if (booking == null) {
            bookingInfoArea.setText("❌ No booking found with PNR: " + pnr);
            cancelBtn.setEnabled(false);
            return;
        }

        if ("Cancelled".equals(booking.getBookingStatus())) {
            bookingInfoArea.setText("⚠️ This booking is already CANCELLED");
            cancelBtn.setEnabled(false);
            return;
        }

        // Display booking info
        StringBuilder info = new StringBuilder();
        info.append("📋 Booking Details\n");
        info.append("PNR: ").append(booking.getPnr()).append("\n");
        info.append("Train: ").append(booking.getTrainNumber()).append("\n");
        info.append("Date: ").append(booking.getJourneyDate()).append("\n");
        info.append("Class: ").append(booking.getSeatClass()).append("\n");
        info.append("Fare: ₹").append(String.format("%.2f", booking.getFare())).append("\n");
        info.append("Status: ").append(booking.getBookingStatus()).append("\n");
        
        // Calculate refund (simplified: 80% if >24hrs before journey)
        double refund = calculateRefund(booking);
        refundField.setText("₹" + String.format("%.2f", refund));
        cancelBtn.setEnabled(true);
        
        bookingInfoArea.setText(info.toString());
    }

    private double calculateRefund(Booking booking) {
        // Simplified refund logic
        long daysUntilJourney = java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), booking.getJourneyDate());
        if (daysUntilJourney > 1) return booking.getFare() * 0.8; // 80% refund
        else if (daysUntilJourney == 1) return booking.getFare() * 0.5; // 50% refund
        else return booking.getFare() * 0.1; // 10% refund (last minute)
    }

    private void processCancellation(ActionEvent e) {
        String pnr = pnrField.getText().trim().toUpperCase();
        double refund = Double.parseDouble(refundField.getText().replace("₹", ""));
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Cancel booking " + pnr + "?\nRefund: ₹" + String.format("%.2f", refund), 
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (bookingDAO.cancelBooking(pnr) && cancellationDAO.recordCancellation(pnr, refund)) {
                JOptionPane.showMessageDialog(this, "✅ Booking cancelled successfully!\nRefund will be processed.", "Success", JOptionPane.INFORMATION_MESSAGE);
                searchBooking(); // Refresh display
            } else {
                JOptionPane.showMessageDialog(this, "❌ Cancellation failed", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}