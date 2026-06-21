package com.railwayreservation.service;

import com.railwayreservation.model.Manageable;
import com.railwayreservation.model.Train;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer providing full CRUD for trains, plus search.
 * Implements Manageable to demonstrate interface-based polymorphism
 * for CRUD abstraction (required: CRUD Operations, OOP Concepts).
 */
public class TrainService implements Manageable {

    private static List<Train> trains = FileStorage.loadTrains();

    static {
        if (trains.isEmpty()) seedSampleTrains();
    }

    private static void seedSampleTrains() {
        trains.add(new Train("TR-101", "Tezgam Express", "Karachi", "Lahore", "2026-07-01",
                "08:00 AM", "08:30 PM", "Express", 1500.0, 60));
        trains.add(new Train("TR-102", "Green Line", "Lahore", "Islamabad", "2026-07-01",
                "09:30 AM", "02:00 PM", "Express", 1200.0, 50));
        trains.add(new Train("TR-103", "Khyber Mail", "Peshawar", "Karachi", "2026-07-02",
                "06:00 AM", "11:45 PM", "Mail", 2200.0, 70));
        trains.add(new Train("TR-104", "Allama Iqbal Express", "Sialkot", "Karachi", "2026-07-02",
                "07:15 AM", "10:00 PM", "Express", 2000.0, 65));
        trains.add(new Train("TR-105", "Shalimar Express", "Lahore", "Karachi", "2026-07-03",
                "10:00 AM", "11:00 PM", "Express", 1900.0, 70));
        trains.add(new Train("TR-106", "Jaffar Express", "Quetta", "Peshawar", "2026-07-03",
                "11:00 AM", "06:00 AM", "Mail", 1700.0, 55));
        FileStorage.saveTrains(trains);
    }

    // ── CRUD via Manageable interface ──
    @Override
    public void add(Object obj) {
        if (!(obj instanceof Train)) throw new IllegalArgumentException("Expected a Train object");
        trains.add((Train) obj);
        FileStorage.saveTrains(trains);
    }

    @Override
    public void delete(String trainId) {
        trains.removeIf(t -> t.getTrainId().equalsIgnoreCase(trainId));
        FileStorage.saveTrains(trains);
    }

    @Override
    public void update(String trainId, Object obj) {
        if (!(obj instanceof Train)) throw new IllegalArgumentException("Expected a Train object");
        delete(trainId);
        trains.add((Train) obj);
        FileStorage.saveTrains(trains);
    }

    @Override
    public Object search(String trainId) {
        return getTrainById(trainId);
    }

    // ── Typed convenience methods used by the GUI ──
    public boolean addTrain(Train train) {
        if (getTrainById(train.getTrainId()) != null) return false;
        add(train);
        return true;
    }

    public List<Train> getAllTrains() {
        return new ArrayList<>(trains);
    }

    public Train getTrainById(String trainId) {
        return trains.stream()
                .filter(t -> t.getTrainId().equalsIgnoreCase(trainId))
                .findFirst().orElse(null);
    }

    public boolean updateTrain(Train updated) {
        if (getTrainById(updated.getTrainId()) == null) return false;
        update(updated.getTrainId(), updated);
        return true;
    }

    public boolean deleteTrain(String trainId) {
        if (getTrainById(trainId) == null) return false;
        delete(trainId);
        return true;
    }

    public List<Train> searchTrains(String source, String destination, String date) {
        return trains.stream()
                .filter(t -> source == null || source.isBlank() || t.getSource().equalsIgnoreCase(source.trim()))
                .filter(t -> destination == null || destination.isBlank() || t.getDestination().equalsIgnoreCase(destination.trim()))
                .filter(t -> date == null || date.isBlank() || t.getDate().equals(date.trim()))
                .collect(Collectors.toList());
    }

    public List<Train> searchByKeyword(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        if (k.isEmpty()) return getAllTrains();
        return trains.stream()
                .filter(t -> t.getTrainId().toLowerCase().contains(k)
                        || t.getTrainName().toLowerCase().contains(k)
                        || t.getSource().toLowerCase().contains(k)
                        || t.getDestination().toLowerCase().contains(k)
                        || t.getType().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public boolean reserveSeats(String trainId, int count) {
        Train t = getTrainById(trainId);
        if (t == null || !t.hasAvailableSeats(count)) return false;
        t.reserveSeats(count);
        FileStorage.saveTrains(trains);
        return true;
    }

    public void releaseSeats(String trainId, int count) {
        Train t = getTrainById(trainId);
        if (t != null) {
            t.releaseSeats(count);
            FileStorage.saveTrains(trains);
        }
    }
}