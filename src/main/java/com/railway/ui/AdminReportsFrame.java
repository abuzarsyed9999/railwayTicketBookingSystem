package com.railway.ui;

import com.railway.dao.BookingDAO;
import com.railway.dao.TrainDAO;
import com.railway.model.Booking;
import com.railway.model.Train;
import com.railway.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AdminReportsFrame extends JFrame {
    private JComboBox<String> reportTypeCombo;
    private JButton generateBtn, backBtn, exitBtn;
    private JTextArea reportArea;
    private JTable dataTable;
    private DefaultTableModel tableModel;
    private DashboardFrame dashboard;

    public AdminReportsFrame(DashboardFrame dashboard) {
        this.dashboard = dashboard;
        initComponents();
    }

    private void initComponents() {
        setTitle("📊 Admin Reports Dashboard");
        setSize(800, 650);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(new Color(240, 240, 240));

        // === Report Controls ===
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder("📈 Generate Report"));
        
        controlPanel.add(new JLabel("Report Type:"));
        reportTypeCombo = new JComboBox<>(new String[]{
            "📋 All Bookings", 
            "💰 Revenue Summary", 
            "🚂 Train Occupancy",
            "🔄 Cancellations Report"
        });
        controlPanel.add(reportTypeCombo);
        
        generateBtn = new JButton("🔍 Generate Report");
        controlPanel.add(generateBtn);

        // === Report Display ===
        reportArea = new JTextArea(15, 70);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 11));
        reportArea.setEditable(false);
        reportArea.setBackground(new Color(255, 255, 240));
        JScrollPane reportScroll = new JScrollPane(reportArea);

        // === Data Table ===
        String[] columns = {"Column1", "Column2", "Column3", "Column4", "Column5"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        dataTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(dataTable);

        // Tabbed view
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📝 Report Text", reportScroll);
        tabbedPane.addTab("📊 Data Table", tableScroll);

        // === Buttons ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        backBtn = new JButton("🔙 Back to Dashboard");
        exitBtn = new JButton("❌ Exit");
        btnPanel.add(backBtn);
        btnPanel.add(exitBtn);

        // === Add to Frame ===
        add(controlPanel, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);

        // === Actions ===
        generateBtn.addActionListener(e -> generateReport());
        backBtn.addActionListener(e -> { this.dispose(); if (dashboard != null) dashboard.setVisible(true); });
        exitBtn.addActionListener(e -> System.exit(0));
    }

    private void generateReport() {
        String reportType = (String) reportTypeCombo.getSelectedItem();
        reportArea.setText("🔄 Generating report... Please wait.\n");
        
        switch (reportType) {
            case "📋 All Bookings":
                showAllBookingsReport();
                break;
            case "💰 Revenue Summary":
                showRevenueReport();
                break;
            case "🚂 Train Occupancy":
                showOccupancyReport();
                break;
            case "🔄 Cancellations Report":
                showCancellationsReport();
                break;
        }
    }

    private void showAllBookingsReport() {
        StringBuilder report = new StringBuilder("📋 ALL BOOKINGS REPORT\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        // Reset table
        tableModel.setColumnIdentifiers(new String[]{"PNR", "Train", "PassengerID", "Date", "Class", "Fare", "Status"});
        tableModel.setRowCount(0);
        
        String query = "SELECT b.pnr, b.train_number, b.passenger_id, b.journey_date, b.seat_class, b.fare, b.booking_status FROM bookings b ORDER BY b.booking_time DESC";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            int count = 0;
            double totalRevenue = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("pnr"),
                    rs.getString("train_number"),
                    rs.getInt("passenger_id"),
                    rs.getDate("journey_date"),
                    rs.getString("seat_class"),
                    "₹" + rs.getDouble("fare"),
                    rs.getString("booking_status")
                };
                tableModel.addRow(row);
                
                if ("Confirmed".equals(rs.getString("booking_status"))) {
                    totalRevenue += rs.getDouble("fare");
                }
                count++;
            }
            
            report.append("Total Bookings: ").append(count).append("\n");
            report.append("Confirmed Revenue: ₹").append(String.format("%.2f", totalRevenue)).append("\n");
            report.append("\n✅ Report generated successfully!");
            
        } catch (SQLException e) {
            report.append("❌ Error: ").append(e.getMessage());
            e.printStackTrace();
        }
        
        reportArea.setText(report.toString());
    }

    private void showRevenueReport() {
        StringBuilder report = new StringBuilder("💰 REVENUE SUMMARY\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        tableModel.setColumnIdentifiers(new String[]{"Class", "Bookings", "Total Revenue"});
        tableModel.setRowCount(0);
        
        String query = "SELECT seat_class, COUNT(*) as count, SUM(fare) as revenue FROM bookings WHERE booking_status='Confirmed' GROUP BY seat_class";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            double grandTotal = 0;
            while (rs.next()) {
                double revenue = rs.getDouble("revenue");
                grandTotal += revenue;
                Object[] row = {
                    rs.getString("seat_class"),
                    rs.getInt("count"),
                    "₹" + String.format("%.2f", revenue)
                };
                tableModel.addRow(row);
            }
            
            report.append("Revenue by Class:\n");
            report.append("-".repeat(40)).append("\n");
            for (int i = 0; i < tableModel.getRowCount(); i++) {
                report.append(tableModel.getValueAt(i, 0)).append(": ")
                      .append(tableModel.getValueAt(i, 2)).append("\n");
            }
            report.append("-".repeat(40)).append("\n");
            report.append("GRAND TOTAL: ₹").append(String.format("%.2f", grandTotal)).append("\n");
            
        } catch (SQLException e) {
            report.append("❌ Error: ").append(e.getMessage());
        }
        
        reportArea.setText(report.toString());
    }

    private void showOccupancyReport() {
        StringBuilder report = new StringBuilder("🚂 TRAIN OCCUPANCY REPORT\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        tableModel.setColumnIdentifiers(new String[]{"Train No", "Train Name", "Route", "Booked", "Capacity", "Occupancy %"});
        tableModel.setRowCount(0);
        
        String query = "SELECT t.train_number, t.train_name, CONCAT(t.source_station, ' → ', t.destination_station) as route, " +
                      "COUNT(b.pnr) as booked, t.total_ac_seats + t.total_sleeper_seats + t.total_general_seats as capacity " +
                      "FROM trains t LEFT JOIN bookings b ON t.train_number = b.train_number AND b.booking_status='Confirmed' " +
                      "GROUP BY t.train_number";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                int booked = rs.getInt("booked");
                int capacity = rs.getInt("capacity");
                double occupancy = capacity > 0 ? (booked * 100.0 / capacity) : 0;
                
                Object[] row = {
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("route"),
                    booked,
                    capacity,
                    String.format("%.1f%%", occupancy)
                };
                tableModel.addRow(row);
            }
            
            report.append("Top 5 Most Booked Trains:\n");
            report.append("-".repeat(50)).append("\n");
            for (int i = 0; i < Math.min(5, tableModel.getRowCount()); i++) {
                report.append((i+1)).append(". ").append(tableModel.getValueAt(i, 1))
                      .append(" (").append(tableModel.getValueAt(i, 5)).append(" full)\n");
            }
            
        } catch (SQLException e) {
            report.append("❌ Error: ").append(e.getMessage());
        }
        
        reportArea.setText(report.toString());
    }

    private void showCancellationsReport() {
        StringBuilder report = new StringBuilder("🔄 CANCELLATIONS REPORT\n");
        report.append("Generated: ").append(LocalDate.now()).append("\n");
        report.append("=".repeat(60)).append("\n\n");
        
        tableModel.setColumnIdentifiers(new String[]{"CancellationID", "PNR", "Refund Amount", "Cancelled At"});
        tableModel.setRowCount(0);
        
        String query = "SELECT c.cancellation_id, c.pnr, c.refund_amount, c.cancellation_time " +
                      "FROM cancellations c ORDER BY c.cancellation_time DESC LIMIT 50";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            double totalRefund = 0;
            int count = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("cancellation_id"),
                    rs.getString("pnr"),
                    "₹" + rs.getDouble("refund_amount"),
                    rs.getTimestamp("cancellation_time")
                };
                tableModel.addRow(row);
                totalRefund += rs.getDouble("refund_amount");
                count++;
            }
            
            report.append("Total Cancellations: ").append(count).append("\n");
            report.append("Total Refunds Processed: ₹").append(String.format("%.2f", totalRefund)).append("\n");
            
        } catch (SQLException e) {
            report.append("❌ Error: ").append(e.getMessage());
        }
        
        reportArea.setText(report.toString());
    }
}