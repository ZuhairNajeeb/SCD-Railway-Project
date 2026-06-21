package com.railwayreservation.service;

import com.railwayreservation.model.Manageable;
import com.railwayreservation.model.Ticket;
import com.railwayreservation.model.Train;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Service layer providing full CRUD for tickets (bookings), working with
 * TrainService to keep seat availability in sync.
 * Implements Manageable for interface-based CRUD abstraction.
 */
public class TicketService implements Manageable {

    private static final List<Ticket> tickets = FileStorage.loadTickets();
    private static final Random RANDOM = new Random();

    private final TrainService trainService;

    public TicketService(TrainService trainService) {
        this.trainService = trainService;
    }

    // ── CREATE: book a ticket ──
    public Ticket bookTicket(String passengerUsername, String trainId, Train.SeatClass seatClass,
                             int numberOfSeats, String journeyDate) {
        Train train = trainService.getTrainById(trainId);
        if (train == null) return null;
        if (!trainService.reserveSeats(trainId, numberOfSeats)) return null;

        double fare = train.calculateFare(seatClass, numberOfSeats);
        String ticketId = "TKT-" + (1000 + RANDOM.nextInt(9000));
        int seatNumber = (train.getTotalSeats() - train.getAvailableSeats());

        Ticket ticket = new Ticket(ticketId, passengerUsername, trainId, train.getTrainName(),
                train.getRoute(), seatClass, seatNumber, numberOfSeats, fare, journeyDate);
        tickets.add(ticket);
        FileStorage.saveTickets(tickets);
        return ticket;
    }

    // ── READ ──
    public List<Ticket> getAllTickets() {
        return new ArrayList<>(tickets);
    }

    public List<Ticket> getTicketsForPassenger(String username) {
        return tickets.stream()
                .filter(t -> t.getPassengerUsername().equalsIgnoreCase(username))
                .collect(Collectors.toList());
    }

    public Ticket getTicketById(String ticketId) {
        return tickets.stream()
                .filter(t -> t.getTicketId().equalsIgnoreCase(ticketId))
                .findFirst().orElse(null);
    }

    // ── UPDATE / cancel ──
    public boolean cancelTicket(String ticketId) {
        Ticket t = getTicketById(ticketId);
        if (t == null || Ticket.STATUS_CANCELLED.equals(t.getStatus())) return false;
        t.setStatus(Ticket.STATUS_CANCELLED);
        trainService.releaseSeats(t.getTrainId(), t.getNumberOfSeats());
        FileStorage.saveTickets(tickets);
        return true;
    }

    // ── SEARCH ──
    public List<Ticket> searchTickets(String keyword) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        if (k.isEmpty()) return getAllTickets();
        return tickets.stream()
                .filter(t -> t.getTicketId().toLowerCase().contains(k)
                        || t.getTrainName().toLowerCase().contains(k)
                        || t.getPassengerUsername().toLowerCase().contains(k)
                        || t.getStatus().toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    // ── Manageable interface ──
    @Override
    public void add(Object obj) {
        if (obj instanceof Ticket) {
            tickets.add((Ticket) obj);
            FileStorage.saveTickets(tickets);
        }
    }

    @Override
    public void delete(String id) {
        cancelTicket(id);
    }

    @Override
    public void update(String id, Object obj) {
        // status updates go through cancelTicket()
    }

    @Override
    public Object search(String id) {
        return getTicketById(id);
    }
}