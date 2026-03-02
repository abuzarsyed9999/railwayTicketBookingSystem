package com.railway.model;

public class Train {
    private String trainNumber;
    private String trainName;
    private String sourceStation;
    private String destinationStation;
    private String departureTime;
    private String arrivalTime;
    private int totalAcSeats;
    private int totalSleeperSeats;
    private int totalGeneralSeats;

    // Constructor
    public Train(String trainNumber, String trainName, String sourceStation, 
                 String destinationStation, String departureTime, String arrivalTime,
                 int totalAcSeats, int totalSleeperSeats, int totalGeneralSeats) {
        this.trainNumber = trainNumber;
        this.trainName = trainName;
        this.sourceStation = sourceStation;
        this.destinationStation = destinationStation;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.totalAcSeats = totalAcSeats;
        this.totalSleeperSeats = totalSleeperSeats;
        this.totalGeneralSeats = totalGeneralSeats;
    }

    // Getters and Setters
    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public String getSourceStation() { return sourceStation; }
    public void setSourceStation(String sourceStation) { this.sourceStation = sourceStation; }

    public String getDestinationStation() { return destinationStation; }
    public void setDestinationStation(String destinationStation) { this.destinationStation = destinationStation; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public int getTotalAcSeats() { return totalAcSeats; }
    public void setTotalAcSeats(int totalAcSeats) { this.totalAcSeats = totalAcSeats; }

    public int getTotalSleeperSeats() { return totalSleeperSeats; }
    public void setTotalSleeperSeats(int totalSleeperSeats) { this.totalSleeperSeats = totalSleeperSeats; }

    public int getTotalGeneralSeats() { return totalGeneralSeats; }
    public void setTotalGeneralSeats(int totalGeneralSeats) { this.totalGeneralSeats = totalGeneralSeats; }

    @Override
    public String toString() {
        return trainNumber + " - " + trainName + " (" + sourceStation + " → " + destinationStation + ")";
    }
}