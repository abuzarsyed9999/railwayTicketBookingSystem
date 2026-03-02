package com.railway.ui;

import javax.swing.*;

public class MainApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Optional: Add simple login check here later
            new TrainSearchFrame().setVisible(true);
        });
    }
}