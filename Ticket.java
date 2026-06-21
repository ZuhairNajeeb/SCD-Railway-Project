package com.railwayreservation.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a single ticket booking made by a passenger.
 * Demonstrates: Encapsulation, Constructors, Composition.
 */
public class Ticket implements Serializable, Printable {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static final String STATUS_BOOKED = "BOOKED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private String ticketId;
    private String passengerUsername;
    private String trainId;
    private String trainName;
    private String route;
    private Train.SeatClass seatClass;
    private int seatNumber;
    private int numberOfSeats;
    private double fare;
    private String journeyDate;
    private String bookedOn;
    private String status;

    public Ticket(String ticketId, String passengerUsername, String trainId, String trainName,
                  String route, Train.SeatClass seatClass, int seatNumber, int numberOfSeats,
                  double fare, String journeyDate) {
        this.ticketId = ticketId;
        this.passengerUsername = passengerUsername;
        this.trainId = trainId;
        this.trainName = trainName;
        this.route = route;
        this.seatClass = seatClass;
        this.seatNumber = seatNumber;
        this.numberOfSeats = numberOfSeats;
        this.fare = fare;
        this.journeyDate = journeyDate;
        this.bookedOn = LocalDateTime.now().format(FORMATTER);
        this.status = STATUS_BOOKED;
    }

    public String getTicketId() { return ticketId; }
    public String getPassengerUsername() { return passengerUsername; }
    public String getTrainId() { return trainId; }
    public String getTrainName() { return trainName; }
    public String getRoute() { return route; }
    public Train.SeatClass getSeatClass() { return seatClass; }
    public int getSeatNumber() { return seatNumber; }
    public int getNumberOfSeats() { return numberOfSeats; }
    public double getFare() { return fare; }
    public String getJourneyDate() { return journeyDate; }
    public String getBookedOn() { return bookedOn; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String getDetails() {
        return "Ticket ID: " + ticketId + "\n" +
                "Train: " + trainName + " (" + trainId + ")\n" +
                "Route: " + route + "\n" +
                "Journey Date: " + journeyDate + "\n" +
                "Class: " + seatClass + "\n" +
                "Seat Number: " + seatNumber + "\n" +
                "Seats Booked: " + numberOfSeats + "\n" +
                "Fare: Rs. " + String.format("%.2f", fare) + "\n" +
                "Status: " + status + "\n" +
                "Booked On: " + bookedOn;
    }

    @Override
    public String getSummary() {
        return ticketId + " - " + trainName + " - " + journeyDate + " - " + status;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s (%s) | Seat %d | Rs.%.2f | %s",
                ticketId, trainName, journeyDate, seatClass, seatNumber, fare, status);
    }
}