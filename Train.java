package com.railwayreservation.model;

import java.io.Serializable;

/**
 * Represents a train route/schedule in the system.
 * Demonstrates: Encapsulation, Constructors (overloaded), Polymorphism
 * (SeatClass enum with per-constant fare multiplier behavior).
 */
public class Train implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum SeatClass {
        ECONOMY("Economy") {
            @Override public double fareMultiplier() { return 1.0; }
        },
        BUSINESS("Business") {
            @Override public double fareMultiplier() { return 1.75; }
        },
        AC_SLEEPER("AC Sleeper") {
            @Override public double fareMultiplier() { return 2.5; }
        };

        private final String displayName;
        SeatClass(String displayName) { this.displayName = displayName; }
        public abstract double fareMultiplier();
        @Override public String toString() { return displayName; }
    }

    private String trainId;
    private String trainName;
    private String source;
    private String destination;
    private String date;
    private String departureTime;
    private String arrivalTime;
    private String type;          // e.g. "Express", "Mail", "Local"
    private double baseFare;
    private int totalSeats;
    private int availableSeats;

    public Train(String trainId, String trainName, String source, String destination, String date,
                 String departureTime, String arrivalTime, String type, double baseFare, int totalSeats) {
        this.trainId = trainId;
        this.trainName = trainName;
        this.source = source;
        this.destination = destination;
        this.date = date;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.type = type;
        this.baseFare = baseFare;
        this.totalSeats = totalSeats;
        this.availableSeats = totalSeats;
    }

    // Overloaded constructor: used when reloading from file with seats already booked
    public Train(String trainId, String trainName, String source, String destination, String date,
                 String departureTime, String arrivalTime, String type, double baseFare,
                 int totalSeats, int availableSeats) {
        this(trainId, trainName, source, destination, date, departureTime, arrivalTime, type, baseFare, totalSeats);
        this.availableSeats = availableSeats;
    }

    public double calculateFare(SeatClass seatClass) {
        return baseFare * seatClass.fareMultiplier();
    }

    public double calculateFare(SeatClass seatClass, int passengers) {
        return calculateFare(seatClass) * passengers;
    }

    public String getTrainId() { return trainId; }
    public void setTrainId(String trainId) { this.trainId = trainId; }

    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String departureTime) { this.departureTime = departureTime; }

    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String arrivalTime) { this.arrivalTime = arrivalTime; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getBaseFare() { return baseFare; }
    public void setBaseFare(double baseFare) { this.baseFare = baseFare; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public String getRoute() { return source + " -> " + destination; }

    public boolean hasAvailableSeats(int requested) {
        return availableSeats >= requested;
    }

    public void reserveSeats(int count) {
        this.availableSeats -= count;
    }

    public void releaseSeats(int count) {
        this.availableSeats = Math.min(totalSeats, this.availableSeats + count);
    }

    @Override
    public String toString() {
        return trainId + " | " + trainName + " | " + getRoute() + " | " + date
                + " | Seats: " + availableSeats + "/" + totalSeats;
    }
}