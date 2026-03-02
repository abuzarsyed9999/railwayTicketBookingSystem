package com.railway.ui;

import com.railway.dao.BookingDAO;
import com.railway.dao.PassengerDAO;
import com.railway.model.Booking;
import com.railway.model.Passenger;
import com.railway.model.Train;
import com.railway.dao.TrainDAO;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ViewTicketFrame extends JFrame {
    private JTextField pnrField, passengerIdField;
    private JButton searchPnrBtn, searchPassengerBtn, backBtn, exitBtn;
    private JTextArea ticketDisplay;
    private JTable bookingsTable;
    private DefaultTableModel tableModel;
    
    private BookingDAO bookingDAO;
    private PassengerDAO passengerDAO;
    private TrainDAO trainDAO;
    private DashboardFrame dashboard;

    public ViewTicketFrame(DashboardFrame dashboard) {
        this.dashboard = dashboard;
        bookingDAO = new BookingDAO();
        passengerDAO = new PassengerDAO();
        trainDAO = new TrainDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("🎫 View Ticket / Booking History");
        setSize(700, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(245, 245, 245));

        // === TOP: Search Panel ===
        JPanel searchPanel = new JPanel(new GridLayout(2, 3, 10, 10));
        searchPanel.setBorder(BorderFactory.createTitledBorder("🔍 Search Booking"));
        searchPanel.setBackground(Color.WHITE);

        searchPanel.add(new JLabel("PNR Number:"));
        pnrField = new JTextField();
        searchPnrBtn = new JButton("Search by PNR");
        searchPanel.add(pnrField);
        searchPanel.add(searchPnrBtn);

        searchPanel.add(new JLabel("Passenger ID:"));
        passengerIdField = new JTextField();
        searchPassengerBtn = new JButton("Search by Passenger");
        searchPanel.add(passengerIdField);
        searchPanel.add(searchPassengerBtn);

        // === MIDDLE: Ticket Display / Table ===
        ticketDisplay = new JTextArea();
        ticketDisplay.setFont(new Font("Monospaced", Font.PLAIN, 12));
        ticketDisplay.setEditable(false);
        ticketDisplay.setBackground(new Color(255, 255, 224)); // Light yellow
        JScrollPane ticketScroll = new JScrollPane(ticketDisplay);
        ticketScroll.setPreferredSize(new Dimension(650, 250));

        // Table for booking history
        String[] columns = {"PNR", "Train", "Date", "Class", "Seats", "Fare", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingsTable = new JTable(tableModel);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = new JScrollPane(bookingsTable);

        // Tabbed pane for two views
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("🎫 Ticket Details", ticketScroll);
        tabbedPane.addTab("📋 Booking History", tableScroll);

        // === BOTTOM: Buttons ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        backBtn = new JButton("🔙 Back to Home");
        exitBtn = new JButton("❌ Exit");
        btnPanel.add(backBtn);
        btnPanel.add(exitBtn);

        // === ADD TO FRAME ===
        add(searchPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // === ACTION LISTENERS ===
        searchPnrBtn.addActionListener(e -> searchByPnr());
        searchPassengerBtn.addActionListener(e -> searchByPassenger());
        
        // Show ticket details when table row selected
        bookingsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && bookingsTable.getSelectedRow() != -1) {
                String pnr = (String) tableModel.getValueAt(bookingsTable.getSelectedRow(), 0);
                showTicketByPnr(pnr);
            }
        });
        
        backBtn.addActionListener(e -> {
            this.dispose();
            if (dashboard != null) dashboard.setVisible(true);
        });
        exitBtn.addActionListener(e -> System.exit(0));
    }

    // Search by PNR
    private void searchByPnr() {
        String pnr = pnrField.getText().trim().toUpperCase();
        if (pnr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a PNR number", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        showTicketByPnr(pnr);
    }

    // Display ticket by PNR
    private void showTicketByPnr(String pnr) {
        Booking booking = bookingDAO.getBookingByPNR(pnr);
        if (booking == null) {
            ticketDisplay.setText("❌ No booking found with PNR: " + pnr);
            return;
        }

        Passenger passenger = passengerDAO.getPassengerById(booking.getPassengerId());
        Train train = trainDAO.getTrainByNumber(booking.getTrainNumber());
        
        if (passenger == null || train == null) {
            ticketDisplay.setText("❌ Error loading booking details");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String formattedDate = booking.getJourneyDate().format(formatter);

        // Build ticket text
        StringBuilder ticket = new StringBuilder();
        ticket.append("╔════════════════════════════════════╗\n");
        ticket.append("║   🚂 RAILWAY TICKET CONFIRMED 🎫   ║\n");
        ticket.append("╠════════════════════════════════════╣\n");
        ticket.append("║ PNR: ").append(String.format("%-30s", booking.getPnr())).append("║\n");
        ticket.append("╠────────────────────────────────────╣\n");
        ticket.append("║ Passenger: ").append(String.format("%-27s", passenger.getName())).append("║\n");
        ticket.append("║ Age/Gender: ").append(String.format("%-26s", passenger.getAge() + "/" + passenger.getGender())).append("║\n");
        ticket.append("║ Contact: ").append(String.format("%-29s", passenger.getContact())).append("║\n");
        ticket.append("╠────────────────────────────────────╣\n");
        ticket.append("║ Train: ").append(String.format("%-31s", train.getTrainName() + " (" + train.getTrainNumber() + ")")).append("║\n");
        ticket.append("║ Route: ").append(String.format("%-31s", train.getSourceStation() + " → " + train.getDestinationStation())).append("║\n");
        ticket.append("║ Date: ").append(String.format("%-32s", formattedDate)).append("║\n");
        ticket.append("║ Departure: ").append(String.format("%-27s", train.getDepartureTime())).append("║\n");
        ticket.append("╠────────────────────────────────────╣\n");
        ticket.append("║ Class: ").append(String.format("%-31s", booking.getSeatClass())).append("║\n");
        ticket.append("║ Seat(s): ").append(String.format("%-29s", booking.getSeatNumber() != null ? booking.getSeatNumber() : "N/A")).append("║\n");
        ticket.append("║ Status: ").append(String.format("%-30s", booking.getBookingStatus())).append("║\n");
        ticket.append("║ Fare Paid: ₹").append(String.format("%-23.2f", booking.getFare())).append("║\n");
        ticket.append("╠────────────────────────────────────╣\n");
        ticket.append("║ ⚠️  Carry valid ID during travel    ║\n");
        ticket.append("╚════════════════════════════════════╝");

        ticketDisplay.setText(ticket.toString());
    }

    // Search by Passenger ID - show all bookings
    private void searchByPassenger() {
        try {
            int passengerId = Integer.parseInt(passengerIdField.getText().trim());
            Passenger passenger = passengerDAO.getPassengerById(passengerId);
            
            if (passenger == null) {
                JOptionPane.showMessageDialog(this, "No passenger found with ID: " + passengerId, "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Clear table and load bookings
            tableModel.setRowCount(0);
            List<Booking> bookings = bookingDAO.getBookingsByPassenger(passengerId);
            
            if (bookings.isEmpty()) {
                ticketDisplay.setText("✅ Passenger found: " + passenger.getName() + "\n\n📭 No bookings found for this passenger.");
                return;
            }

            // Populate table
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            for (Booking b : bookings) {
                Train t = trainDAO.getTrainByNumber(b.getTrainNumber());
                String trainName = (t != null) ? t.getTrainName() : b.getTrainNumber();
                
                Object[] row = {
                    b.getPnr(),
                    trainName,
                    b.getJourneyDate().format(formatter),
                    b.getSeatClass(),
                    b.getSeatNumber() != null ? b.getSeatNumber() : "-",
                    "₹" + String.format("%.2f", b.getFare()),
                    b.getBookingStatus()
                };
                tableModel.addRow(row);
            }

            ticketDisplay.setText("✅ Showing " + bookings.size() + " booking(s) for: " + passenger.getName());
            JOptionPane.showMessageDialog(this, bookings.size() + " booking(s) found!", "Search Complete", JOptionPane.INFORMATION_MESSAGE);

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Passenger ID (number)", "Input Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}