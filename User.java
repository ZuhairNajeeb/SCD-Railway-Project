package com.railwayreservation.model;

import java.io.Serializable;

/**
 * Abstract base class for any person who can log into the system.
 * Demonstrates: Abstraction, Encapsulation, Inheritance, Constructors.
 */
public abstract class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String username;
    private String password;
    private String name;
    private String email;
    private String phone;

    public User(String username, String password, String name, String email, String phone) {
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.phone = phone;
    }

    // Abstract methods — every subclass must define its own role/permissions
    public abstract String getRole();
    public abstract String getAccessSummary();

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public boolean checkPassword(String attempt) {
        return password != null && password.equals(attempt);
    }

    @Override
    public String toString() {
        return name + " (" + username + ") - " + getRole();
    }
}