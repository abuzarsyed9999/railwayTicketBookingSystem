package com.railway.dao;

import com.railway.model.Passenger;
import com.railway.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PassengerDAO {

    // ==================== CREATE ====================
    // Add a new passenger and return generated ID
    public int addPassenger(Passenger passenger) {
        String query = "INSERT INTO passengers (name, age, gender, contact, email) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, passenger.getName());
            pstmt.setInt(2, passenger.getAge());
            pstmt.setString(3, passenger.getGender());
            pstmt.setString(4, passenger.getContact());
            pstmt.setString(5, passenger.getEmail());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1); // Return generated passenger_id
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Return -1 if insertion failed
    }

    // ==================== READ ====================
    // Get passenger by ID
    public Passenger getPassengerById(int passengerId) {
        String query = "SELECT * FROM passengers WHERE passenger_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, passengerId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return new Passenger(
                    rs.getInt("passenger_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("contact"),
                    rs.getString("email")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // Get ALL passengers (useful for admin panel)
    public List<Passenger> getAllPassengers() {
        List<Passenger> passengers = new ArrayList<>();
        String query = "SELECT * FROM passengers";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                passengers.add(new Passenger(
                    rs.getInt("passenger_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("contact"),
                    rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return passengers;
    }

    // Search passengers by name or contact
    public List<Passenger> searchPassengers(String keyword) {
        List<Passenger> passengers = new ArrayList<>();
        String query = "SELECT * FROM passengers WHERE name LIKE ? OR contact LIKE ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            String searchParam = "%" + keyword + "%";
            pstmt.setString(1, searchParam);
            pstmt.setString(2, searchParam);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                passengers.add(new Passenger(
                    rs.getInt("passenger_id"),
                    rs.getString("name"),
                    rs.getInt("age"),
                    rs.getString("gender"),
                    rs.getString("contact"),
                    rs.getString("email")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return passengers;
    }

    // ==================== UPDATE ====================
    // Update passenger details
    public boolean updatePassenger(Passenger passenger) {
        String query = "UPDATE passengers SET name=?, age=?, gender=?, contact=?, email=? WHERE passenger_id=?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, passenger.getName());
            pstmt.setInt(2, passenger.getAge());
            pstmt.setString(3, passenger.getGender());
            pstmt.setString(4, passenger.getContact());
            pstmt.setString(5, passenger.getEmail());
            pstmt.setInt(6, passenger.getPassengerId());
            
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ==================== DELETE ====================
    // Delete passenger by ID
    public boolean deletePassenger(int passengerId) {
        // ⚠️ Note: If passenger has bookings, this may fail due to FOREIGN KEY constraint
        // You may want to handle cancellations first in real app
        String query = "DELETE FROM passengers WHERE passenger_id = ?";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, passengerId);
            return pstmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Error deleting passenger (may have existing bookings):");
            e.printStackTrace();
            return false;
        }
    }

    // Delete passenger AND their related bookings (Cascading delete - optional)
    public boolean deletePassengerWithBookings(int passengerId) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // Start transaction
            
            // First delete related bookings
            String deleteBookings = "DELETE FROM bookings WHERE passenger_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteBookings)) {
                pstmt.setInt(1, passengerId);
                pstmt.executeUpdate();
            }
            
            // Then delete passenger
            String deletePassenger = "DELETE FROM passengers WHERE passenger_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deletePassenger)) {
                pstmt.setInt(1, passengerId);
                int result = pstmt.executeUpdate();
                
                conn.commit(); // Commit transaction
                return result > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Error in cascading delete:");
            e.printStackTrace();
            return false;
        }
    }
}