package com.railway.dao;

import com.railway.model.Booking;
import com.railway.util.DBConnection;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BookingDAO {

    // Generate unique 10-char PNR: e.g., "PNR8A3F9B2C"
    private String generatePNR() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder pnr = new StringBuilder("PNR");
        Random rand = new Random();
        for (int i = 0; i < 7; i++) {
            pnr.append(chars.charAt(rand.nextInt(chars.length())));
        }
        return pnr.toString();
    }

    // Check seat availability for a train + class + date
    public int getAvailableSeats(String trainNumber, String seatClass, LocalDate journeyDate) {
        String query = "SELECT COUNT(*) FROM bookings WHERE train_number=? AND seat_class=? AND journey_date=? AND booking_status='Confirmed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, trainNumber);
            pstmt.setString(2, seatClass);
            pstmt.setDate(3, java.sql.Date.valueOf(journeyDate));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int booked = rs.getInt(1);
                int total = getTotalSeats(trainNumber, seatClass);
                return Math.max(0, total - booked);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // Get total seats for a train class from trains table
    private int getTotalSeats(String trainNumber, String seatClass) {
        String query = "SELECT total_ac_seats, total_sleeper_seats, total_general_seats FROM trains WHERE train_number=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, trainNumber);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                switch (seatClass) {
                    case "AC": return rs.getInt("total_ac_seats");
                    case "Sleeper": return rs.getInt("total_sleeper_seats");
                    case "General": return rs.getInt("total_general_seats");
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    // CREATE: Book a ticket
    public String bookTicket(Booking booking) {
        // Check availability
        int available = getAvailableSeats(booking.getTrainNumber(), booking.getSeatClass(), booking.getJourneyDate());
        String status = (available > 0) ? "Confirmed" : "Waitlisted";
        Integer waitlistPos = (status.equals("Waitlisted")) ? getNextWaitlistPosition(booking.getTrainNumber(), booking.getSeatClass(), booking.getJourneyDate()) : null;
        String seatNum = (status.equals("Confirmed")) ? generateSeatNumber(booking.getTrainNumber(), booking.getSeatClass(), booking.getJourneyDate()) : null;

        String pnr = generatePNR();
        String query = "INSERT INTO bookings (pnr, train_number, passenger_id, journey_date, seat_number, seat_class, fare, booking_status, waitlist_position) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, pnr);
            pstmt.setString(2, booking.getTrainNumber());
            pstmt.setInt(3, booking.getPassengerId());
            pstmt.setDate(4, java.sql.Date.valueOf(booking.getJourneyDate()));
            pstmt.setString(5, seatNum);
            pstmt.setString(6, booking.getSeatClass());
            pstmt.setDouble(7, booking.getFare());
            pstmt.setString(8, status);
            pstmt.setObject(9, waitlistPos);
            
            if (pstmt.executeUpdate() > 0) return pnr;
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Helper: Get next waitlist position
    private int getNextWaitlistPosition(String trainNumber, String seatClass, LocalDate journeyDate) {
        String query = "SELECT COUNT(*) FROM bookings WHERE train_number=? AND seat_class=? AND journey_date=? AND booking_status='Waitlisted'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, trainNumber);
            pstmt.setString(2, seatClass);
            pstmt.setDate(3, java.sql.Date.valueOf(journeyDate));
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) + 1;
        } catch (SQLException e) { e.printStackTrace(); }
        return 1;
    }

    // Helper: Generate simple seat number (e.g., "A12", "S5")
    private String generateSeatNumber(String trainNumber, String seatClass, LocalDate journeyDate) {
        String prefix = seatClass.equals("AC") ? "A" : seatClass.equals("Sleeper") ? "S" : "G";
        int nextSeat = getAvailableSeats(trainNumber, seatClass, journeyDate) + 1; // simplified
        return prefix + nextSeat;
    }

    // READ: Get booking by PNR
    public Booking getBookingByPNR(String pnr) {
        String query = "SELECT * FROM bookings WHERE pnr=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, pnr);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Booking(
                    rs.getString("pnr"), rs.getString("train_number"), rs.getInt("passenger_id"),
                    rs.getDate("journey_date").toLocalDate(), rs.getString("seat_number"),
                    rs.getString("seat_class"), rs.getDouble("fare"), rs.getString("booking_status"),
                    rs.getObject("waitlist_position", Integer.class), rs.getTimestamp("booking_time")
                );
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // READ: Get bookings by passenger ID
    public List<Booking> getBookingsByPassenger(int passengerId) {
        List<Booking> bookings = new ArrayList<>();
        String query = "SELECT * FROM bookings WHERE passenger_id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, passengerId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                bookings.add(new Booking(
                    rs.getString("pnr"), rs.getString("train_number"), rs.getInt("passenger_id"),
                    rs.getDate("journey_date").toLocalDate(), rs.getString("seat_number"),
                    rs.getString("seat_class"), rs.getDouble("fare"), rs.getString("booking_status"),
                    rs.getObject("waitlist_position", Integer.class), rs.getTimestamp("booking_time")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return bookings;
    }

    // UPDATE: Cancel a booking
    public boolean cancelBooking(String pnr) {
        String query = "UPDATE bookings SET booking_status='Cancelled' WHERE pnr=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, pnr);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // DELETE: Remove booking record (use with caution)
    public boolean deleteBooking(String pnr) {
        String query = "DELETE FROM bookings WHERE pnr=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, pnr);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}