package com.railwayreservation.ui;

import com.railwayreservation.model.Admin;
import com.railwayreservation.model.Passenger;
import com.railwayreservation.model.Ticket;
import com.railwayreservation.model.Train;
import com.railwayreservation.service.AuthService;
import com.railwayreservation.service.TicketService;
import com.railwayreservation.service.TrainService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Admin dashboard: overview stats, full Train CRUD (Add/Update/Delete/Search),
 * all-tickets view, and a passenger list.
 */
public class AdminDashboard extends JFrame {

    private final Admin admin;
    private final TrainService trainService = new TrainService();
    private final TicketService ticketService = new TicketService(trainService);
    private final AuthService authService = new AuthService();

    private JPanel contentPanel;
    private JLabel pageTitleLabel;

    private DefaultTableModel trainModel;
    private JTable trainTable;
    private DefaultTableModel ticketModel;
    private JTable ticketTable;
    private DefaultTableModel passengerModel;
    private JTable passengerTable;

    public AdminDashboard(Admin admin) {
        this.admin = admin;
        setTitle("Admin Dashboard - Railway Reservation System");
        setSize(1180, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        add(root);

        showDashboard();
        setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel p = new JPanel(null);
        p.setBackground(Theme.SIDEBAR);
        p.setPreferredSize(new Dimension(215, 700));

        JLabel logo = new JLabel("RailGo Admin", SwingConstants.CENTER);
        logo.setBounds(0, 20, 215, 28);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        p.add(logo);

        JLabel uname = new JLabel(admin.getName(), SwingConstants.CENTER);
        uname.setBounds(0, 56, 215, 18);
        uname.setForeground(Color.WHITE);
        uname.setFont(Theme.FONT_LABEL);
        JLabel urole = new JLabel("Administrator", SwingConstants.CENTER);
        urole.setBounds(0, 74, 215, 16);
        urole.setForeground(new Color(255, 213, 79));
        urole.setFont(Theme.FONT_SMALL);
        p.add(uname); p.add(urole);

        JSeparator sep = new JSeparator();
        sep.setBounds(15, 102, 185, 1);
        p.add(sep);

        String[][] items = {
                {"Dashboard", "dash"},
                {"Manage Trains", "trains"},
                {"All Tickets", "tickets"},
                {"Passengers", "passengers"},
        };

        int y = 114;
        for (String[] item : items) {
            RoundedButton btn = new RoundedButton(item[0], Theme.SIDEBAR);
            btn.setBounds(8, y, 199, 38);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(0, 16, 0, 0));
            btn.setForeground(Theme.SUBTEXT_ON_DARK);
            final String action = item[1];
            btn.addActionListener(e -> navigate(action));
            p.add(btn);
            y += 46;
        }

        RoundedButton logout = new RoundedButton("Logout", Theme.DANGER);
        logout.setBounds(8, 640, 199, 38);
        logout.addActionListener(e -> {
            if (UIUtils.confirm(this, "Logout from admin panel?")) {
                dispose();
                new LoginFrame();
            }
        });
        p.add(logout);
        return p;
    }

    private void navigate(String action) {
        switch (action) {
            case "dash": showDashboard(); break;
            case "trains": showTrains(); break;
            case "tickets": showTickets(); break;
            case "passengers": showPassengers(); break;
        }
    }

    private JPanel buildMain() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Theme.BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.SIDEBAR);
        topBar.setPreferredSize(new Dimension(0, 56));
        topBar.setBorder(new EmptyBorder(0, 24, 0, 24));

        pageTitleLabel = new JLabel("Dashboard");
        pageTitleLabel.setForeground(Color.WHITE);
        pageTitleLabel.setFont(Theme.FONT_TITLE);
        topBar.add(pageTitleLabel, BorderLayout.WEST);

        JLabel badge = new JLabel("ADMIN PANEL");
        badge.setForeground(new Color(255, 213, 79));
        badge.setFont(Theme.FONT_SMALL);
        topBar.add(badge, BorderLayout.EAST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Theme.BG);
        contentPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        p.add(topBar, BorderLayout.NORTH);
        p.add(contentPanel, BorderLayout.CENTER);
        return p;
    }

    private void setContent(JPanel panel, String title) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        pageTitleLabel.setText(title);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ── DASHBOARD (stat cards) ──
    private void showDashboard() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(Theme.BG);

        List<Train> trains = trainService.getAllTrains();
        List<Ticket> tickets = ticketService.getAllTickets();
        List<Passenger> passengers = authService.getAllPassengers();

        long activeTickets = tickets.stream().filter(t -> Ticket.STATUS_BOOKED.equals(t.getStatus())).count();
        double totalRevenue = tickets.stream()
                .filter(t -> Ticket.STATUS_BOOKED.equals(t.getStatus()))
                .mapToDouble(Ticket::getFare).sum();
        int totalSeats = trains.stream().mapToInt(Train::getTotalSeats).sum();
        int availableSeats = trains.stream().mapToInt(Train::getAvailableSeats).sum();

        JPanel statsRow = new JPanel(new GridLayout(1, 5, 16, 0));
        statsRow.setBackground(Theme.BG);
        statsRow.add(UIUtils.statCard(String.valueOf(trains.size()), "Total Trains", Theme.PRIMARY));
        statsRow.add(UIUtils.statCard(String.valueOf(activeTickets), "Active Tickets", Theme.SUCCESS));
        statsRow.add(UIUtils.statCard(String.valueOf(passengers.size()), "Registered Passengers", Theme.INFO));
        statsRow.add(UIUtils.statCard(availableSeats + "/" + totalSeats, "Seats Available", Theme.WARNING));
        statsRow.add(UIUtils.statCard("Rs. " + String.format("%.0f", totalRevenue), "Total Revenue", Theme.PRIMARY_D));

        JPanel recentSection = UIUtils.sectionPanel("Recent Bookings");
        DefaultTableModel recentModel = new DefaultTableModel(
                new Object[]{"Ticket ID", "Passenger", "Train", "Date", "Fare", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable recentTable = new JTable(recentModel);
        UIUtils.styleTable(recentTable);
        tickets.stream()
                .sorted((a, b) -> b.getBookedOn().compareTo(a.getBookedOn()))
                .limit(8)
                .forEach(t -> recentModel.addRow(new Object[]{
                        t.getTicketId(), t.getPassengerUsername(), t.getTrainName(),
                        t.getJourneyDate(), String.format("Rs. %.2f", t.getFare()), t.getStatus()
                }));
        recentSection.add(UIUtils.styledScroll(recentTable), BorderLayout.CENTER);

        panel.add(statsRow, BorderLayout.NORTH);
        panel.add(recentSection, BorderLayout.CENTER);
        setContent(panel, "Dashboard");
    }

    // ── MANAGE TRAINS (CRUD) ──
    private void showTrains() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(Theme.BG);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchRow.setBackground(Theme.BG);
        JTextField searchField = UIUtils.styledField("Search by ID, name, or route");
        searchField.setPreferredSize(new Dimension(240, 34));
        searchRow.add(UIUtils.styledLabel("Search:"));
        searchRow.add(searchField);
        topRow.add(searchRow, BorderLayout.WEST);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        actionRow.setBackground(Theme.BG);
        RoundedButton addBtn = new RoundedButton("Add Train", Theme.PRIMARY);
        addBtn.setPreferredSize(new Dimension(120, 34));
        RoundedButton updateBtn = new RoundedButton("Update Selected", Color.WHITE);
        updateBtn.setForeground(Theme.PRIMARY);
        updateBtn.setColors(Color.WHITE, Theme.CARD_HOVER);
        updateBtn.setBorderPainted(true);
        updateBtn.setPreferredSize(new Dimension(150, 34));
        RoundedButton deleteBtn = new RoundedButton("Delete Selected", Theme.DANGER);
        deleteBtn.setPreferredSize(new Dimension(150, 34));
        actionRow.add(addBtn);
        actionRow.add(updateBtn);
        actionRow.add(deleteBtn);
        topRow.add(actionRow, BorderLayout.EAST);

        trainModel = new DefaultTableModel(
                new Object[]{"Train ID", "Name", "Route", "Date", "Departure", "Arrival", "Type", "Fare", "Total Seats", "Available"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        trainTable = new JTable(trainModel);
        UIUtils.styleTable(trainTable);

        searchField.addCaretListener(e -> refreshTrainTable(trainService.searchByKeyword(searchField.getText())));
        addBtn.addActionListener(e -> openTrainForm(null));
        updateBtn.addActionListener(e -> {
            int row = trainTable.getSelectedRow();
            if (row == -1) { UIUtils.showError(this, "Please select a train to update."); return; }
            String trainId = (String) trainModel.getValueAt(row, 0);
            openTrainForm(trainService.getTrainById(trainId));
        });
        deleteBtn.addActionListener(e -> {
            int row = trainTable.getSelectedRow();
            if (row == -1) { UIUtils.showError(this, "Please select a train to delete."); return; }
            String trainId = (String) trainModel.getValueAt(row, 0);
            if (!UIUtils.confirm(this, "Delete train " + trainId + "? This cannot be undone.")) return;
            trainService.deleteTrain(trainId);
            UIUtils.showSuccess(this, "Train deleted successfully.");
            refreshTrainTable(trainService.getAllTrains());
        });

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(UIUtils.styledScroll(trainTable), BorderLayout.CENTER);

        refreshTrainTable(trainService.getAllTrains());
        setContent(panel, "Manage Trains");
    }

    private void refreshTrainTable(List<Train> trains) {
        trainModel.setRowCount(0);
        for (Train t : trains) {
            trainModel.addRow(new Object[]{
                    t.getTrainId(), t.getTrainName(), t.getRoute(), t.getDate(),
                    t.getDepartureTime(), t.getArrivalTime(), t.getType(),
                    String.format("Rs. %.2f", t.getBaseFare()), t.getTotalSeats(), t.getAvailableSeats()
            });
        }
    }

    private void openTrainForm(Train existing) {
        boolean isUpdate = existing != null;

        JTextField idField = UIUtils.styledField("Train ID");
        JTextField nameField = UIUtils.styledField("Train Name");
        JTextField sourceField = UIUtils.styledField("Source");
        JTextField destField = UIUtils.styledField("Destination");
        JTextField dateField = UIUtils.styledField("yyyy-MM-dd");
        JTextField depField = UIUtils.styledField("Departure (e.g. 08:00 AM)");
        JTextField arrField = UIUtils.styledField("Arrival (e.g. 08:00 PM)");
        JComboBox<String> typeBox = new JComboBox<>(new String[]{"Express", "Mail", "Local"});
        JTextField fareField = UIUtils.styledField("Base Fare");
        JTextField seatsField = UIUtils.styledField("Total Seats");

        if (isUpdate) {
            idField.setText(existing.getTrainId());
            idField.setEditable(false);
            nameField.setText(existing.getTrainName());
            sourceField.setText(existing.getSource());
            destField.setText(existing.getDestination());
            dateField.setText(existing.getDate());
            depField.setText(existing.getDepartureTime());
            arrField.setText(existing.getArrivalTime());
            typeBox.setSelectedItem(existing.getType());
            fareField.setText(String.valueOf(existing.getBaseFare()));
            seatsField.setText(String.valueOf(existing.getTotalSeats()));
        }

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Train ID:")); form.add(idField);
        form.add(new JLabel("Train Name:")); form.add(nameField);
        form.add(new JLabel("Source:")); form.add(sourceField);
        form.add(new JLabel("Destination:")); form.add(destField);
        form.add(new JLabel("Date:")); form.add(dateField);
        form.add(new JLabel("Departure:")); form.add(depField);
        form.add(new JLabel("Arrival:")); form.add(arrField);
        form.add(new JLabel("Type:")); form.add(typeBox);
        form.add(new JLabel("Base Fare:")); form.add(fareField);
        form.add(new JLabel("Total Seats:")); form.add(seatsField);

        int result = JOptionPane.showConfirmDialog(this, form,
                isUpdate ? "Update Train" : "Add New Train",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        if (UIUtils.isEmpty(idField.getText(), nameField.getText(), sourceField.getText(),
                destField.getText(), dateField.getText(), depField.getText(), arrField.getText())) {
            UIUtils.showError(this, "Please fill in all fields.");
            return;
        }
        if (!UIUtils.isNumeric(fareField.getText()) || Double.parseDouble(fareField.getText()) <= 0) {
            UIUtils.showError(this, "Base fare must be a positive number.");
            return;
        }
        if (!UIUtils.isPositiveInt(seatsField.getText())) {
            UIUtils.showError(this, "Total seats must be a positive whole number.");
            return;
        }

        double fare = Double.parseDouble(fareField.getText().trim());
        int seats = Integer.parseInt(seatsField.getText().trim());

        if (isUpdate) {
            int seatDelta = seats - existing.getTotalSeats();
            int newAvailable = Math.max(0, existing.getAvailableSeats() + seatDelta);
            Train updated = new Train(idField.getText().trim(), nameField.getText().trim(),
                    sourceField.getText().trim(), destField.getText().trim(), dateField.getText().trim(),
                    depField.getText().trim(), arrField.getText().trim(),
                    (String) typeBox.getSelectedItem(), fare, seats, newAvailable);
            trainService.updateTrain(updated);
            UIUtils.showSuccess(this, "Train updated successfully.");
        } else {
            Train newTrain = new Train(idField.getText().trim(), nameField.getText().trim(),
                    sourceField.getText().trim(), destField.getText().trim(), dateField.getText().trim(),
                    depField.getText().trim(), arrField.getText().trim(),
                    (String) typeBox.getSelectedItem(), fare, seats);
            boolean added = trainService.addTrain(newTrain);
            if (!added) {
                UIUtils.showError(this, "A train with this ID already exists.");
                return;
            }
            UIUtils.showSuccess(this, "Train added successfully.");
        }
        refreshTrainTable(trainService.getAllTrains());
    }

    // ── ALL TICKETS ──
    private void showTickets() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchRow.setBackground(Theme.BG);
        JTextField searchField = UIUtils.styledField("Search ticket / passenger / train / status");
        searchField.setPreferredSize(new Dimension(280, 34));
        searchRow.add(UIUtils.styledLabel("Search:"));
        searchRow.add(searchField);

        ticketModel = new DefaultTableModel(
                new Object[]{"Ticket ID", "Passenger", "Train", "Route", "Date", "Class", "Seat", "Fare", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ticketTable = new JTable(ticketModel);
        UIUtils.styleTable(ticketTable);

        searchField.addCaretListener(e -> refreshTicketTable(ticketService.searchTickets(searchField.getText())));

        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(UIUtils.styledScroll(ticketTable), BorderLayout.CENTER);

        refreshTicketTable(ticketService.getAllTickets());
        setContent(panel, "All Tickets");
    }

    private void refreshTicketTable(List<Ticket> tickets) {
        ticketModel.setRowCount(0);
        for (Ticket t : tickets) {
            ticketModel.addRow(new Object[]{
                    t.getTicketId(), t.getPassengerUsername(), t.getTrainName(), t.getRoute(),
                    t.getJourneyDate(), t.getSeatClass(), t.getSeatNumber(),
                    String.format("Rs. %.2f", t.getFare()), t.getStatus()
            });
        }
    }

    // ── PASSENGERS ──
    private void showPassengers() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchRow.setBackground(Theme.BG);
        JTextField searchField = UIUtils.styledField("Search by username, name, or email");
        searchField.setPreferredSize(new Dimension(280, 34));
        searchRow.add(UIUtils.styledLabel("Search:"));
        searchRow.add(searchField);

        passengerModel = new DefaultTableModel(
                new Object[]{"Username", "Full Name", "Email", "Phone", "CNIC", "Tickets Booked"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        passengerTable = new JTable(passengerModel);
        UIUtils.styleTable(passengerTable);

        searchField.addCaretListener(e -> refreshPassengerTable(searchField.getText()));

        panel.add(searchRow, BorderLayout.NORTH);
        panel.add(UIUtils.styledScroll(passengerTable), BorderLayout.CENTER);

        refreshPassengerTable("");
        setContent(panel, "Passengers");
    }

    private void refreshPassengerTable(String keyword) {
        passengerModel.setRowCount(0);
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Passenger p : authService.getAllPassengers()) {
            if (!k.isEmpty() && !p.getUsername().toLowerCase().contains(k)
                    && !p.getName().toLowerCase().contains(k)
                    && !p.getEmail().toLowerCase().contains(k)) continue;
            long ticketCount = ticketService.getTicketsForPassenger(p.getUsername()).size();
            passengerModel.addRow(new Object[]{
                    p.getUsername(), p.getName(), p.getEmail(), p.getPhone(), p.getCnic(), ticketCount
            });
        }
    }
}