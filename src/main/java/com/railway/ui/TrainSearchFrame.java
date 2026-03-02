package com.railway.ui;

import com.railway.dao.TrainDAO;
import com.railway.model.Train;
import com.railway.util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class TrainSearchFrame extends JFrame {
    private JComboBox<String> sourceCombo, destCombo, classCombo;
    private JTextField dateField;
    private JButton searchBtn, bookBtn, backBtn, exitBtn;
    private JTable trainTable;
    private DefaultTableModel tableModel;
    private TrainDAO trainDAO;
    private List<Train> searchResults;
    private DashboardFrame dashboard; // Reference to Main App

    public TrainSearchFrame(DashboardFrame dashboard) {
        this.dashboard = dashboard;
        trainDAO = new TrainDAO();
        searchResults = new ArrayList<>();
        initComponents();
        loadStationOptions();
    }

    private void initComponents() {
        setTitle("🚂 Search Trains");
        setSize(900, 600);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE); // Don't exit app, just close window
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // === TOP PANEL: Search Form ===
        JPanel searchPanel = new JPanel(new GridLayout(2, 4, 5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Criteria"));

        searchPanel.add(new JLabel("Source:"));
        sourceCombo = new JComboBox<>();
        searchPanel.add(sourceCombo);

        searchPanel.add(new JLabel("Destination:"));
        destCombo = new JComboBox<>();
        searchPanel.add(destCombo);

        searchPanel.add(new JLabel("Journey Date:"));
        dateField = new JTextField(LocalDate.now().toString());
        searchPanel.add(dateField);

        searchPanel.add(new JLabel("Class:"));
        classCombo = new JComboBox<>(new String[]{"AC", "Sleeper", "General"});
        searchPanel.add(classCombo);

        // === BUTTONS ===
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        searchBtn = new JButton("🔍 Search");
        bookBtn = new JButton("🎫 Book Ticket");
        backBtn = new JButton("🔙 Back to Home");
        exitBtn = new JButton("❌ Exit");
        
        bookBtn.setEnabled(false);

        btnPanel.add(searchBtn);
        btnPanel.add(bookBtn);
        btnPanel.add(backBtn);
        btnPanel.add(exitBtn);

        // === TABLE ===
        String[] columns = {"Train No", "Train Name", "Source", "Destination", "Departure", "Arrival", "Available"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table read-only
            }
        };
        trainTable = new JTable(tableModel);
        trainTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        trainTable.setRowHeight(25);
        trainTable.getTableHeader().setReorderingAllowed(false);
        
        // Enable book button on row selection
        trainTable.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting()) {
                    bookBtn.setEnabled(trainTable.getSelectedRow() != -1);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(trainTable);

        // === ADD TO FRAME ===
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.add(searchPanel, BorderLayout.CENTER);
        topPanel.add(btnPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // === ACTIONS ===
        searchBtn.addActionListener(this::searchTrains);
        
        // ✅ UPDATED: Book Button opens BookingForm
        bookBtn.addActionListener(e -> {
            int selectedRow = trainTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a train first", "Selection Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            Train selectedTrain = searchResults.get(selectedRow);
            String journeyDate = dateField.getText();
            
            // Validate date format (basic check)
            try {
                LocalDate.parse(journeyDate);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid date (YYYY-MM-DD)", "Date Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Hide current frame and open BookingForm
            this.setVisible(false);
            new BookingForm(dashboard, selectedTrain, journeyDate).setVisible(true);
        });
        
        backBtn.addActionListener(e -> {
            this.dispose(); // Close Search Frame
            if (dashboard != null) dashboard.setVisible(true); // Show Dashboard
        });

        exitBtn.addActionListener(e -> System.exit(0));
    }

    private void loadStationOptions() {
        List<String> stations = new ArrayList<>();
        String query = "SELECT DISTINCT source_station FROM trains UNION SELECT DISTINCT destination_station FROM trains";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) stations.add(rs.getString(1));
            stations.stream().distinct().sorted().forEach(station -> {
                sourceCombo.addItem(station);
                destCombo.addItem(station);
            });
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading stations: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchTrains(ActionEvent e) {
        String source = (String) sourceCombo.getSelectedItem();
        String dest = (String) destCombo.getSelectedItem();
        
        if (source == null || dest == null || source.equals(dest)) {
            JOptionPane.showMessageDialog(this, "Select valid Source and Destination (must be different)", "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        tableModel.setRowCount(0);
        searchResults.clear();
        List<Train> trains = trainDAO.searchTrains(source, dest);
        
        if (trains.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No trains found for this route", "No Results", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        for (Train t : trains) {
            Object[] row = {
                t.getTrainNumber(), 
                t.getTrainName(), 
                t.getSourceStation(), 
                t.getDestinationStation(), 
                t.getDepartureTime(), 
                t.getArrivalTime(), 
                "Available"
            };
            tableModel.addRow(row);
            searchResults.add(t);
        }
        
        JOptionPane.showMessageDialog(this, trains.size() + " train(s) found!", "Search Complete", JOptionPane.INFORMATION_MESSAGE);
    }
}