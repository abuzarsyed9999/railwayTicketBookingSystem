package com.railway.util;

import com.railway.util.DBConnection;
import java.sql.Connection;

public class TestDBConnection {
    public static void main(String[] args) {
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println(" SUCCESS: Connected to railway_db!");
            try {
                conn.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println(" FAILED: Could not connect to railway_db.");
        }
    }
}




