package com.railway.model;

import java.sql.Timestamp;
import java.time.LocalDate;

public class Booking {
    private String pnr;
    private String trainNumber;
    private int passengerId;
    private LocalDate journeyDate;
    private String seatNumber;
    private String seatClass;  // "AC", "Sleeper", "General"
    private double fare;
    private String bookingStatus; // "Confirmed", "Waitlisted", "Cancelled"
    private Integer waitlistPosition;
    private Timestamp bookingTime;

    // Constructor for new booking (without PNR/time)
    public Booking(String trainNumber, int passengerId, LocalDate journeyDate, 
                   String seatNumber, String seatClass, double fare) {
        this.trainNumber = trainNumber;
        this.passengerId = passengerId;
        this.journeyDate = journeyDate;
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.fare = fare;
        this.bookingStatus = "Confirmed";
    }

    // Full constructor (for existing bookings)
    public Booking(String pnr, String trainNumber, int passengerId, LocalDate journeyDate,
                   String seatNumber, String seatClass, double fare, String bookingStatus,
                   Integer waitlistPosition, Timestamp bookingTime) {
        this.pnr = pnr;
        this.trainNumber = trainNumber;
        this.passengerId = passengerId;
        this.journeyDate = journeyDate;
        this.seatNumber = seatNumber;
        this.seatClass = seatClass;
        this.fare = fare;
        this.bookingStatus = bookingStatus;
        this.waitlistPosition = waitlistPosition;
        this.bookingTime = bookingTime;
    }

    // Getters & Setters
    public String getPnr() { return pnr; }
    public void setPnr(String pnr) { this.pnr = pnr; }
    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
    public int getPassengerId() { return passengerId; }
    public void setPassengerId(int passengerId) { this.passengerId = passengerId; }
    public LocalDate getJourneyDate() { return journeyDate; }
    public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }
    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }
    public String getSeatClass() { return seatClass; }
    public void setSeatClass(String seatClass) { this.seatClass = seatClass; }
    public double getFare() { return fare; }
    public void setFare(double fare) { this.fare = fare; }
    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }
    public Integer getWaitlistPosition() { return waitlistPosition; }
    public void setWaitlistPosition(Integer waitlistPosition) { this.waitlistPosition = waitlistPosition; }
    public Timestamp getBookingTime() { return bookingTime; }
    public void setBookingTime(Timestamp bookingTime) { this.bookingTime = bookingTime; }

    @Override
    public String toString() {
        return "PNR:" + pnr + " | Train:" + trainNumber + " | " + seatClass + ":" + seatNumber + " | " + bookingStatus;
    }
}