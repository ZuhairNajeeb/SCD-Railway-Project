package com.railwayreservation.service;

import com.railwayreservation.model.Admin;
import com.railwayreservation.model.Manageable;
import com.railwayreservation.model.Passenger;
import com.railwayreservation.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles the Login System (required) and passenger registration.
 * Implements Manageable for CRUD abstraction on user accounts.
 *
 * Unlike a purely in-memory design, this service persists accounts to disk
 * via FileStorage so registered users and the seeded admin survive restarts.
 */
public class AuthService implements Manageable {

    private static final List<Passenger> passengers = FileStorage.loadPassengers();
    private static final List<Admin> admins = FileStorage.loadAdmins();

    static {
        if (admins.isEmpty()) {
            admins.add(new Admin("admin", "admin123", "System Administrator",
                    "admin@railway.pk", "0300-0000000", "Operations Manager"));
            FileStorage.saveAdmins(admins);
        }
    }

    // ── CREATE / Registration ──
    public boolean register(Passenger p) {
        boolean exists = passengers.stream().anyMatch(x -> x.getUsername().equalsIgnoreCase(p.getUsername()))
                || admins.stream().anyMatch(a -> a.getUsername().equalsIgnoreCase(p.getUsername()));
        if (exists) return false;
        passengers.add(p);
        FileStorage.savePassengers(passengers);
        return true;
    }

    // ── READ ──
    public List<Passenger> getAllPassengers() {
        return new ArrayList<>(passengers);
    }

    public List<Admin> getAllAdmins() {
        return new ArrayList<>(admins);
    }

    // ── LOGIN — Authentication (polymorphic return type) ──
    public User login(String username, String password) {
        for (Admin a : admins) {
            if (a.getUsername().equalsIgnoreCase(username) && a.checkPassword(password)) return a;
        }
        for (Passenger p : passengers) {
            if (p.getUsername().equalsIgnoreCase(username) && p.checkPassword(password)) return p;
        }
        return null;
    }

    // ── UPDATE (profile edit) ──
    public boolean updatePassengerProfile(String username, String newName, String newPhone,
                                          String newEmail, String newPassword) {
        for (Passenger p : passengers) {
            if (p.getUsername().equalsIgnoreCase(username)) {
                p.setName(newName);
                p.setPhone(newPhone);
                p.setEmail(newEmail);
                if (newPassword != null && !newPassword.isBlank()) p.setPassword(newPassword);
                FileStorage.savePassengers(passengers);
                return true;
            }
        }
        return false;
    }

    // ── DELETE ──
    public boolean deletePassenger(String username) {
        boolean removed = passengers.removeIf(p -> p.getUsername().equalsIgnoreCase(username));
        if (removed) FileStorage.savePassengers(passengers);
        return removed;
    }

    public Passenger searchByUsername(String username) {
        return passengers.stream()
                .filter(p -> p.getUsername().equalsIgnoreCase(username))
                .findFirst().orElse(null);
    }

    // ── Manageable interface implementation ──
    @Override
    public void add(Object obj) {
        if (obj instanceof Passenger) register((Passenger) obj);
    }

    @Override
    public void delete(String id) {
        deletePassenger(id);
    }

    @Override
    public void update(String id, Object obj) {
        // profile updates go through updatePassengerProfile()
    }

    @Override
    public Object search(String id) {
        return searchByUsername(id);
    }
}