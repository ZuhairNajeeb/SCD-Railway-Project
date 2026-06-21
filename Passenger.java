package com.railwayreservation.model;

/**
 * Concrete subclass of User representing a passenger/customer.
 * Demonstrates: Inheritance, Polymorphism (method overriding),
 * Constructors (overloaded).
 */
public class Passenger extends User {

    private static final long serialVersionUID = 1L;

    private String cnic;

    public Passenger(String username, String password, String name,
                     String email, String phone, String cnic) {
        super(username, password, name, email, phone);
        this.cnic = cnic;
    }

    // Overloaded constructor: minimal sign-up, CNIC added later
    public Passenger(String username, String password, String name, String email, String phone) {
        super(username, password, name, email, phone);
        this.cnic = "";
    }

    public String getCnic() { return cnic; }
    public void setCnic(String cnic) { this.cnic = cnic; }

    @Override
    public String getRole() { return "Passenger"; }

    @Override
    public String getAccessSummary() {
        return "Search trains, book tickets, manage own reservations";
    }
}