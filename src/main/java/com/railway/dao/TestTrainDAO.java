package com.railway.dao;
import com.railway.model.Train;
import java.util.List;

public class TestTrainDAO {
    public static void main(String[] args) {
        TrainDAO dao = new TrainDAO();
        
        // Test 1: Get all trains
        System.out.println("=== All Trains ===");
        List<Train> trains = dao.getAllTrains();
        for (Train t : trains) {
            System.out.println(t);
        }
        
        // Test 2: Search trains
        System.out.println("\n=== Search: Hyderabad → Bangalore ===");
        List<Train> searchResults = dao.searchTrains("Hyderabad", "Bangalore");
        for (Train t : searchResults) {
            System.out.println(t);
        }
    }
}
