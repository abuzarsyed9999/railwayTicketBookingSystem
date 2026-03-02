package com.railway.dao;

import com.railway.model.Train;
import com.railway.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TrainDAO {

    // Get all trains from database
    public List<Train> getAllTrains() {
        List<Train> trains = new ArrayList<>();
        String query = "SELECT * FROM trains";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                trains.add(new Train(
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source_station"),
                    rs.getString("destination_station"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getInt("total_ac_seats"),
                    rs.getInt("total_sleeper_seats"),
                    rs.getInt("total_general_seats")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trains;
    }

    // Get train by train number
    public Train getTrainByNumber(String trainNumber) {
        String query = "SELECT * FROM trains WHERE train_number = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, trainNumber);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Train(
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source_station"),
                    rs.getString("destination_station"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getInt("total_ac_seats"),
                    rs.getInt("total_sleeper_seats"),
                    rs.getInt("total_general_seats")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Search trains by source and destination
    public List<Train> searchTrains(String source, String destination) {
        List<Train> trains = new ArrayList<>();
        String query = "SELECT * FROM trains WHERE source_station = ? AND destination_station = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, source);
            pstmt.setString(2, destination);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                trains.add(new Train(
                    rs.getString("train_number"),
                    rs.getString("train_name"),
                    rs.getString("source_station"),
                    rs.getString("destination_station"),
                    rs.getString("departure_time"),
                    rs.getString("arrival_time"),
                    rs.getInt("total_ac_seats"),
                    rs.getInt("total_sleeper_seats"),
                    rs.getInt("total_general_seats")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trains;
    }

    // Add a new train (for Admin)
    public boolean addTrain(Train train) {
        String query = "INSERT INTO trains VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, train.getTrainNumber());
            pstmt.setString(2, train.getTrainName());
            pstmt.setString(3, train.getSourceStation());
            pstmt.setString(4, train.getDestinationStation());
            pstmt.setString(5, train.getDepartureTime());
            pstmt.setString(6, train.getArrivalTime());
            pstmt.setInt(7, train.getTotalAcSeats());
            pstmt.setInt(8, train.getTotalSleeperSeats());
            pstmt.setInt(9, train.getTotalGeneralSeats());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}