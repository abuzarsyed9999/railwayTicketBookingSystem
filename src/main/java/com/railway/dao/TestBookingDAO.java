package com.railway.dao;
import com.railway.model.Booking;
import java.time.LocalDate;

public class TestBookingDAO {
    public static void main(String[] args) {
        BookingDAO dao = new BookingDAO();
        PassengerDAO pDao = new PassengerDAO();
        
        // Ensure we have a passenger
        int passengerId = 1; // Replace with valid ID from your DB
        
        // === BOOK TICKET ===
        System.out.println("=== [CREATE] Booking Ticket ===");
        Booking newBooking = new Booking("12701", passengerId, LocalDate.now().plusDays(2), null, "AC", 1250.00);
        String pnr = dao.bookTicket(newBooking);
        if (pnr != null) {
            System.out.println("✅ Ticket Booked! PNR: " + pnr);
        } else {
            System.out.println("❌ Booking failed");
            return;
        }
        
        // === READ BY PNR ===
        System.out.println("\n=== [READ] Fetch Booking ===");
        Booking fetched = dao.getBookingByPNR(pnr);
        if (fetched != null) System.out.println("🎫 " + fetched);
        
        // === CANCEL ===
        System.out.println("\n=== [UPDATE] Cancel Booking ===");
        if (dao.cancelBooking(pnr)) {
            System.out.println("✅ Booking cancelled");
            Booking afterCancel = dao.getBookingByPNR(pnr);
            System.out.println("🔄 Status: " + afterCancel.getBookingStatus());
        }
    }
}