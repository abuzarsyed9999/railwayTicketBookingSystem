package com.railway.dao;
import com.railway.model.Passenger;

public class TestPassengerDAO {
    public static void main(String[] args) {
        PassengerDAO dao = new PassengerDAO();
        
        // === CREATE ===
        System.out.println("=== [CREATE] Adding New Passenger ===");
        Passenger newPassenger = new Passenger("Syed Abuzar", 21, "M", "9876543210", "abuzar@email.com");
        int generatedId = dao.addPassenger(newPassenger);
        
        if (generatedId != -1) {
            System.out.println("✅ Passenger added with ID: " + generatedId);
        } else {
            System.out.println("❌ Failed to add passenger");
            return;
        }
        
        // === READ ===
        System.out.println("\n=== [READ] Retrieving Passenger by ID ===");
        Passenger retrieved = dao.getPassengerById(generatedId);
        if (retrieved != null) {
            System.out.println("✅ Found: " + retrieved);
        }
        
        // === READ ALL ===
        System.out.println("\n=== [READ] All Passengers ===");
        var all = dao.getAllPassengers();
        for (Passenger p : all) {
            System.out.println("👤 " + p);
        }
        
        // === UPDATE ===
        System.out.println("\n=== [UPDATE] Updating Passenger ===");
        retrieved.setEmail("abuzar.updated@email.com");
        retrieved.setContact("9988776655");
        if (dao.updatePassenger(retrieved)) {
            System.out.println("✅ Passenger updated successfully");
            Passenger updated = dao.getPassengerById(generatedId);
            System.out.println("🔄 Updated: " + updated);
        }
        
        // === SEARCH ===
        System.out.println("\n=== [SEARCH] Searching Passengers ===");
        var results = dao.searchPassengers("Abuzar");
        for (Passenger p : results) {
            System.out.println("🔍 Result: " + p);
        }
        
        // === DELETE ===
        System.out.println("\n=== [DELETE] Deleting Passenger ===");
        System.out.println("⚠️  This will delete passenger ID: " + generatedId);
        if (dao.deletePassenger(generatedId)) {
            System.out.println("✅ Passenger deleted successfully");
        } else {
            System.out.println("❌ Failed to delete (may have existing bookings)");
        }
        
        // Verify deletion
        Passenger afterDelete = dao.getPassengerById(generatedId);
        if (afterDelete == null) {
            System.out.println("✅ Confirmed: Passenger no longer exists in DB");
        }
    }
}