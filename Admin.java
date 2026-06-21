package com.railwayreservation.model;

/**
 * Concrete subclass of User representing an administrator.
 * Demonstrates: Inheritance, Polymorphism.
 */
public class Admin extends User {

    private static final long serialVersionUID = 1L;

    private String designation;

    public Admin(String username, String password, String name,
                 String email, String phone, String designation) {
        super(username, password, name, email, phone);
        this.designation = designation;
    }

    public String getDesignation() { return designation; }
    public void setDesignation(String designation) { this.designation = designation; }

    @Override
    public String getRole() { return "Admin"; }

    @Override
    public String getAccessSummary() {
        return "Manage trains, view all bookings, manage stations and fares";
    }
}