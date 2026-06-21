package com.railwayreservation.service;

import com.railwayreservation.model.*;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles all persistence using Java object serialization to local files.
 * No external database is used (file-based storage only, per project scope).
 *
 * Data files live under "data/" relative to the working directory:
 *   data/trains.dat, data/passengers.dat, data/admins.dat, data/tickets.dat
 */
public class FileStorage {

    private static final String DATA_DIR = "data";
    private static final String TRAINS_FILE     = DATA_DIR + File.separator + "trains.dat";
    private static final String PASSENGERS_FILE = DATA_DIR + File.separator + "passengers.dat";
    private static final String ADMINS_FILE     = DATA_DIR + File.separator + "admins.dat";
    private static final String TICKETS_FILE    = DATA_DIR + File.separator + "tickets.dat";

    static {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) dir.mkdirs();
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String filePath) {
        File file = new File(filePath);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Warning: could not load " + filePath + " -> " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static <T> void saveList(String filePath, List<T> list) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.err.println("Error saving " + filePath + " -> " + e.getMessage());
        }
    }

    public static List<Train> loadTrains() { return loadList(TRAINS_FILE); }
    public static void saveTrains(List<Train> trains) { saveList(TRAINS_FILE, trains); }

    public static List<Passenger> loadPassengers() { return loadList(PASSENGERS_FILE); }
    public static void savePassengers(List<Passenger> passengers) { saveList(PASSENGERS_FILE, passengers); }

    public static List<Admin> loadAdmins() { return loadList(ADMINS_FILE); }
    public static void saveAdmins(List<Admin> admins) { saveList(ADMINS_FILE, admins); }

    public static List<Ticket> loadTickets() { return loadList(TICKETS_FILE); }
    public static void saveTickets(List<Ticket> tickets) { saveList(TICKETS_FILE, tickets); }
}