package com.railway.dao;

import com.railway.util.DBConnection;
import java.sql.*;

public class CancellationDAO {

    // Record a cancellation
    public boolean recordCancellation(String pnr, double refundAmount) {
        String query = "INSERT INTO cancellations (pnr, refund_amount) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, pnr);
            pstmt.setDouble(2, refundAmount);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }

    // Get cancellation history by PNR
    public boolean isCancelled(String pnr) {
        String query = "SELECT COUNT(*) FROM cancellations WHERE pnr=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, pnr);
            ResultSet rs = pstmt.executeQuery();
            return rs.next() && rs.getInt(1) > 0;
        } catch (SQLException e) { e.printStackTrace(); }
        return false;
    }
}