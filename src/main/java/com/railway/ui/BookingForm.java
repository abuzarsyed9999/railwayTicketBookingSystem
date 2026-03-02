package com.railway.ui;

import com.railway.dao.BookingDAO;
import com.railway.dao.PassengerDAO;
import com.railway.model.Booking;
import com.railway.model.Passenger;
import com.railway.model.Train;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class BookingForm extends JFrame {
    // Passenger Fields
    private JTextField nameField, ageField, contactField, emailField;
    private JComboBox<String> genderCombo;
    
    // Booking Fields
    private JComboBox<String> classCombo, seatsCombo;
    private JLabel fareLabel, trainInfoLabel, dateLabel;
    
    // Buttons
    private JButton confirmBtn, backBtn, exitBtn;
    
    // Data
    private Train selectedTrain;
    private String journeyDate;
    private DashboardFrame dashboard;
    private PassengerDAO passengerDAO;
    private BookingDAO bookingDAO;
    
    // Fare rates per class (simplified)
    private static final double FARE_AC = 2.5;
    private static final double FARE_SLEEPER = 1.2;
    private static final double FARE_GENERAL = 0.5;

    public BookingForm(DashboardFrame dashboard, Train train, String date) {
        this.dashboard = dashboard;
        this.selectedTrain = train;
        this.journeyDate = date;
        this.passengerDAO = new PassengerDAO();
        this.bookingDAO = new BookingDAO();
        initComponents();
        loadTrainInfo();
        calculateFare();
    }

    private void initComponents() {
        setTitle("🎫 Book Ticket");
        setSize(600, 700);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        // === TOP: Train Info Panel ===
        JPanel trainPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        trainPanel.setBorder(BorderFactory.createTitledBorder("🚂 Train Details"));
        trainPanel.setBackground(Color.WHITE);
        
        trainInfoLabel = new JLabel();
        dateLabel = new JLabel();
        classCombo = new JComboBox<>(new String[]{"AC", "Sleeper", "General"});
        seatsCombo = new JComboBox<>();
        for (int i = 1; i <= 6; i++) seatsCombo.addItem(String.valueOf(i));
        fareLabel = new JLabel("Fare: ₹0.00", SwingConstants.RIGHT);
        fareLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        trainPanel.add(new JLabel("Train:"));
        trainPanel.add(trainInfoLabel);
        trainPanel.add(new JLabel("Date:"));
        trainPanel.add(dateLabel);
        trainPanel.add(new JLabel("Class:"));
        trainPanel.add(classCombo);
        trainPanel.add(new JLabel("Seats:"));
        trainPanel.add(seatsCombo);
        trainPanel.add(new JLabel(""));
        trainPanel.add(fareLabel);

        // === MIDDLE: Passenger Form ===
        JPanel passengerPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        passengerPanel.setBorder(BorderFactory.createTitledBorder("👤 Passenger Details"));
        passengerPanel.setBackground(Color.WHITE);
        
        nameField = new JTextField();
        ageField = new JTextField();
        contactField = new JTextField();
        emailField = new JTextField();
        genderCombo = new JComboBox<>(new String[]{"M", "F", "O"});
        
        passengerPanel.add(new JLabel("Full Name *:"));
        passengerPanel.add(nameField);
        passengerPanel.add(new JLabel("Age *:"));
        passengerPanel.add(ageField);
        passengerPanel.add(new JLabel("Gender *:"));
        passengerPanel.add(genderCombo);
        passengerPanel.add(new JLabel("Contact *:"));
        passengerPanel.add(contactField);
        passengerPanel.add(new JLabel("Email:"));
        passengerPanel.add(emailField);
        passengerPanel.add(new JLabel("* Required"));

        // === BOTTOM: Buttons ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        confirmBtn = new JButton("✅ Confirm Booking");
        backBtn = new JButton("🔙 Back");
        exitBtn = new JButton("❌ Exit");
        
        // Style buttons
        Font btnFont = new Font("Arial", Font.BOLD, 14);
        confirmBtn.setFont(btnFont);
        confirmBtn.setBackground(new Color(46, 204, 113));
        confirmBtn.setForeground(Color.WHITE);
        backBtn.setFont(btnFont);
        exitBtn.setFont(btnFont);
        
        btnPanel.add(confirmBtn);
        btnPanel.add(backBtn);
        btnPanel.add(exitBtn);

        // === ADD TO FRAME ===
        JPanel contentPanel = new JPanel(new BorderLayout(10, 10));
        contentPanel.setBackground(new Color(245, 245, 245));
        contentPanel.add(trainPanel, BorderLayout.NORTH);
        contentPanel.add(passengerPanel, BorderLayout.CENTER);
        contentPanel.add(btnPanel, BorderLayout.SOUTH);
        
        add(contentPanel, BorderLayout.CENTER);

        // === ACTION LISTENERS ===
        classCombo.addActionListener(e -> calculateFare());
        seatsCombo.addActionListener(e -> calculateFare());
        
        confirmBtn.addActionListener(this::confirmBooking);
        
        backBtn.addActionListener(e -> {
            this.dispose();
            if (dashboard != null) dashboard.setVisible(true);
        });
        
        exitBtn.addActionListener(e -> System.exit(0));
    }

    private void loadTrainInfo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String formattedDate = LocalDate.parse(journeyDate).format(formatter);
        
        trainInfoLabel.setText(selectedTrain.getTrainName() + " (" + selectedTrain.getTrainNumber() + ")");
        dateLabel.setText(formattedDate + " | " + selectedTrain.getSourceStation() + " → " + selectedTrain.getDestinationStation());
    }
//
//    private void calculateFare() {
//        try {
//            String seatClass = (String) classCombo.getSelectedItem();
//            int seats = Integer.parseInt((String) seatsCombo.getSelectedItem());
//            double baseFare = 500; // Base distance fare
//            
//            double classMultiplier = switch (seatClass) {
//                case "AC" -> FARE_AC;
//                case "Sleeper" -> FARE_SLEEPER;
//                default -> FARE_GENERAL;
//            };
//            
//            double total = baseFare * classMultiplier * seats;
//            fareLabel.setText("Fare: ₹" + String.format("%.2f", total));
//        } catch (Exception e) {
//            fareLabel.setText("Fare: ₹0.00");
//        }
//    }
    private void calculateFare() {
        try {
            String seatClass = (String) classCombo.getSelectedItem();
            int seats = Integer.parseInt((String) seatsCombo.getSelectedItem());
            double baseFare = 500; // Base distance fare
            
            // ✅ Traditional switch-case for Java 8 compatibility
            double classMultiplier;
            if (seatClass == null) {
                classMultiplier = FARE_GENERAL;
            } else if (seatClass.equals("AC")) {
                classMultiplier = FARE_AC;
            } else if (seatClass.equals("Sleeper")) {
                classMultiplier = FARE_SLEEPER;
            } else {
                classMultiplier = FARE_GENERAL;
            }
            
            double total = baseFare * classMultiplier * seats;
            fareLabel.setText("Fare: ₹" + String.format("%.2f", total));
        } catch (NumberFormatException e) {
            fareLabel.setText("Fare: ₹0.00");
            System.err.println("❌ Fare calculation error: " + e.getMessage());
        } catch (Exception e) {
            fareLabel.setText("Fare: ₹0.00");
            System.err.println("❌ Unexpected error: " + e.getMessage());
        }
    }

    private void confirmBooking(ActionEvent e) {
        // === VALIDATE INPUTS ===
        if (nameField.getText().trim().isEmpty() || ageField.getText().trim().isEmpty() || 
            contactField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields (*)", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            int age = Integer.parseInt(ageField.getText());
            if (age < 1 || age > 120) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age (1-120)", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // === CREATE PASSENGER ===
        Passenger passenger = new Passenger(
            nameField.getText().trim(),
            Integer.parseInt(ageField.getText()),
            (String) genderCombo.getSelectedItem(),
            contactField.getText().trim(),
            emailField.getText().trim()
        );
        
        int passengerId = passengerDAO.addPassenger(passenger);
        if (passengerId == -1) {
            JOptionPane.showMessageDialog(this, "❌ Failed to save passenger details", "Database Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // === CREATE BOOKING ===
        String seatClass = (String) classCombo.getSelectedItem();
        int seats = Integer.parseInt((String) seatsCombo.getSelectedItem());
        double fare = Double.parseDouble(fareLabel.getText().replace("Fare: ₹", ""));
        
        Booking booking = new Booking(
            selectedTrain.getTrainNumber(),
            passengerId,
            LocalDate.parse(journeyDate),
            null, // seat_number auto-generated in DAO
            seatClass,
            fare
        );
        
        String pnr = bookingDAO.bookTicket(booking);
        
        if (pnr != null) {
            // === SHOW TICKET CONFIRMATION ===
            showTicketConfirmation(pnr, passenger, seatClass, seats, fare);
            clearFields();
        } else {
            JOptionPane.showMessageDialog(this, "❌ Booking failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showTicketConfirmation(String pnr, Passenger passenger, String seatClass, int seats, double fare) {
        StringBuilder ticket = new StringBuilder();
        ticket.append("🎫 **BOOKING CONFIRMED** 🎫\n\n");
        ticket.append("PNR: ").append(pnr).append("\n");
        ticket.append("Passenger: ").append(passenger.getName()).append("\n");
        ticket.append("Train: ").append(selectedTrain.getTrainName()).append(" (").append(selectedTrain.getTrainNumber()).append(")\n");
        ticket.append("Route: ").append(selectedTrain.getSourceStation()).append(" → ").append(selectedTrain.getDestinationStation()).append("\n");
        ticket.append("Date: ").append(journeyDate).append("\n");
        ticket.append("Class: ").append(seatClass).append(" | Seats: ").append(seats).append("\n");
        ticket.append("Fare Paid: ₹").append(String.format("%.2f", fare)).append("\n\n");
        ticket.append("✅ Show this PNR at the station");
        
        JTextArea ticketArea = new JTextArea(ticket.toString());
        ticketArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ticketArea.setEditable(false);
        ticketArea.setLineWrap(true);
        ticketArea.setWrapStyleWord(true);
        
        JScrollPane scrollPane = new JScrollPane(ticketArea);
        scrollPane.setPreferredSize(new Dimension(450, 300));
        
        JOptionPane.showMessageDialog(this, scrollPane, "✅ Ticket Confirmed!", JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearFields() {
        nameField.setText("");
        ageField.setText("");
        contactField.setText("");
        emailField.setText("");
        genderCombo.setSelectedIndex(0);
        seatsCombo.setSelectedIndex(0);
        calculateFare();
        nameField.requestFocus();
    }
}