package com.railwayreservation.ui;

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
 * Main passenger dashboard: search trains, book tickets, view/cancel
 * tickets, edit profile. Sidebar navigation switches between content panels.
 */
public class PassengerDashboard extends JFrame {

    private Passenger user;
    private final TrainService trainService = new TrainService();
    private final TicketService ticketService = new TicketService(trainService);
    private final AuthService authService = new AuthService();

    private JPanel contentPanel;
    private JLabel pageTitleLabel;

    private JTextField fromField, toField, dateField;
    private DefaultTableModel searchModel;
    private JTable searchTable;

    private DefaultTableModel ticketsModel;
    private JTable ticketsTable;

    public PassengerDashboard(Passenger user) {
        this.user = user;
        setTitle("Passenger Dashboard - " + user.getName());
        setSize(1080, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildMain(), BorderLayout.CENTER);
        add(root);

        showSearch();
        setVisible(true);
    }

    private JPanel buildSidebar() {
        JPanel p = new JPanel(null);
        p.setBackground(Theme.SIDEBAR);
        p.setPreferredSize(new Dimension(210, 660));

        JLabel logo = new JLabel("RailGo", SwingConstants.CENTER);
        logo.setBounds(0, 22, 210, 30);
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 17));
        p.add(logo);

        JLabel uname = new JLabel(user.getName(), SwingConstants.CENTER);
        uname.setBounds(0, 62, 210, 20);
        uname.setForeground(Color.WHITE);
        uname.setFont(Theme.FONT_LABEL);
        JLabel urole = new JLabel("Passenger", SwingConstants.CENTER);
        urole.setBounds(0, 82, 210, 16);
        urole.setForeground(Theme.SUBTEXT_ON_DARK);
        urole.setFont(Theme.FONT_SMALL);
        p.add(uname); p.add(urole);

        JSeparator sep = new JSeparator();
        sep.setBounds(15, 112, 180, 1);
        p.add(sep);

        String[][] navItems = {
                {"Search Trains", "search"},
                {"My Tickets", "tickets"},
                {"My Profile", "profile"},
        };

        int y = 126;
        for (String[] item : navItems) {
            RoundedButton btn = new RoundedButton(item[0], Theme.SIDEBAR);
            btn.setBounds(10, y, 190, 38);
            btn.setHorizontalAlignment(SwingConstants.LEFT);
            btn.setBorder(new EmptyBorder(0, 16, 0, 0));
            btn.setForeground(Theme.SUBTEXT_ON_DARK);
            final String action = item[1];
            btn.addActionListener(e -> {
                switch (action) {
                    case "search": showSearch(); break;
                    case "tickets": showMyTickets(); break;
                    case "profile": showProfile(); break;
                }
            });
            p.add(btn);
            y += 46;
        }

        RoundedButton logout = new RoundedButton("Logout", Theme.DANGER);
        logout.setBounds(10, 600, 190, 38);
        logout.addActionListener(e -> {
            if (UIUtils.confirm(this, "Logout from your account?")) {
                dispose();
                new LoginFrame();
            }
        });
        p.add(logout);

        return p;
    }

    private JPanel buildMain() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(Theme.SIDEBAR);
        topBar.setPreferredSize(new Dimension(0, 56));
        topBar.setBorder(new EmptyBorder(0, 24, 0, 24));

        pageTitleLabel = new JLabel("Search Trains");
        pageTitleLabel.setForeground(Color.WHITE);
        pageTitleLabel.setFont(Theme.FONT_TITLE);
        topBar.add(pageTitleLabel, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + user.getName());
        welcome.setForeground(Theme.SUBTEXT_ON_DARK);
        welcome.setFont(Theme.FONT_BODY);
        topBar.add(welcome, BorderLayout.EAST);

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(Theme.BG);
        contentPanel.setBorder(new EmptyBorder(20, 24, 20, 24));

        main.add(topBar, BorderLayout.NORTH);
        main.add(contentPanel, BorderLayout.CENTER);
        return main;
    }

    private void setContent(JPanel panel, String title) {
        contentPanel.removeAll();
        contentPanel.add(panel, BorderLayout.CENTER);
        pageTitleLabel.setText(title);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    // ── SEARCH & BOOK ──
    private void showSearch() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);

        JPanel searchBar = UIUtils.sectionPanel("Find Your Train");
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        fields.setBackground(Theme.CARD);

        fromField = UIUtils.styledField("e.g. Lahore");
        fromField.setPreferredSize(new Dimension(140, 34));
        toField = UIUtils.styledField("e.g. Karachi");
        toField.setPreferredSize(new Dimension(140, 34));
        dateField = UIUtils.styledField("yyyy-MM-dd");
        dateField.setPreferredSize(new Dimension(130, 34));

        RoundedButton searchBtn = new RoundedButton("Search", Theme.PRIMARY);
        searchBtn.setPreferredSize(new Dimension(110, 34));
        RoundedButton clearBtn = new RoundedButton("Show All", Color.WHITE);
        clearBtn.setForeground(Theme.PRIMARY);
        clearBtn.setColors(Color.WHITE, Theme.CARD_HOVER);
        clearBtn.setBorderPainted(true);
        clearBtn.setPreferredSize(new Dimension(110, 34));

        fields.add(UIUtils.styledLabel("From:"));
        fields.add(fromField);
        fields.add(UIUtils.styledLabel("To:"));
        fields.add(toField);
        fields.add(UIUtils.styledLabel("Date:"));
        fields.add(dateField);
        fields.add(searchBtn);
        fields.add(clearBtn);
        searchBar.add(fields, BorderLayout.CENTER);

        searchModel = new DefaultTableModel(
                new Object[]{"Train ID", "Name", "Route", "Date", "Departure", "Arrival", "Type", "Fare", "Seats", "Action"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 9; }
        };
        searchTable = new JTable(searchModel);
        UIUtils.styleTable(searchTable);
        searchTable.getColumn("Action").setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            RoundedButton b = new RoundedButton("Book", Theme.PRIMARY);
            b.setPreferredSize(new Dimension(70, 26));
            return b;
        });
        searchTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = searchTable.rowAtPoint(e.getPoint());
                int col = searchTable.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 9) {
                    String trainId = (String) searchModel.getValueAt(row, 0);
                    openBookingDialog(trainId);
                }
            }
        });

        searchBtn.addActionListener(e -> refreshSearchTable(
                trainService.searchTrains(fromField.getText(), toField.getText(), dateField.getText())));
        clearBtn.addActionListener(e -> {
            fromField.setText(""); toField.setText(""); dateField.setText("");
            refreshSearchTable(trainService.getAllTrains());
        });

        panel.add(searchBar, BorderLayout.NORTH);
        panel.add(UIUtils.styledScroll(searchTable), BorderLayout.CENTER);

        refreshSearchTable(trainService.getAllTrains());
        setContent(panel, "Search Trains");
    }

    private void refreshSearchTable(List<Train> trains) {
        searchModel.setRowCount(0);
        for (Train t : trains) {
            searchModel.addRow(new Object[]{
                    t.getTrainId(), t.getTrainName(), t.getRoute(), t.getDate(),
                    t.getDepartureTime(), t.getArrivalTime(), t.getType(),
                    String.format("Rs. %.2f", t.getBaseFare()),
                    t.getAvailableSeats() + " / " + t.getTotalSeats(), "Book"
            });
        }
    }

    private void openBookingDialog(String trainId) {
        Train train = trainService.getTrainById(trainId);
        if (train == null) {
            UIUtils.showError(this, "Train not found.");
            return;
        }
        if (train.getAvailableSeats() <= 0) {
            UIUtils.showError(this, "Sorry, this train is fully booked.");
            return;
        }

        JComboBox<Train.SeatClass> classBox = new JComboBox<>(Train.SeatClass.values());
        classBox.setFont(Theme.FONT_BODY);
        JTextField seatsField = UIUtils.styledField("Number of seats");

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(new JLabel("Seat Class:"));
        form.add(classBox);
        form.add(Box.createVerticalStrut(10));
        form.add(new JLabel("Number of Seats:"));
        form.add(seatsField);

        int result = JOptionPane.showConfirmDialog(this, form, "Book: " + train.getTrainName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        if (!UIUtils.isPositiveInt(seatsField.getText())) {
            UIUtils.showError(this, "Please enter a valid number of seats.");
            return;
        }
        int seats = Integer.parseInt(seatsField.getText().trim());
        Train.SeatClass seatClass = (Train.SeatClass) classBox.getSelectedItem();

        if (!train.hasAvailableSeats(seats)) {
            UIUtils.showError(this, "Only " + train.getAvailableSeats() + " seat(s) available.");
            return;
        }

        Ticket ticket = ticketService.bookTicket(user.getUsername(), trainId, seatClass, seats, train.getDate());
        if (ticket == null) {
            UIUtils.showError(this, "Booking failed. Please try again.");
            return;
        }

        UIUtils.showSuccess(this, "Booking confirmed!\n\nTicket ID: " + ticket.getTicketId()
                + "\nTotal Fare: Rs. " + String.format("%.2f", ticket.getFare()));
        new TicketReceiptFrame(ticket);
        refreshSearchTable(trainService.getAllTrains());
    }

    // ── MY TICKETS ──
    private void showMyTickets() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(Theme.BG);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(Theme.BG);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        searchRow.setBackground(Theme.BG);
        JTextField searchField = UIUtils.styledField("Search tickets");
        searchField.setPreferredSize(new Dimension(220, 34));
        RoundedButton cancelBtn = new RoundedButton("Cancel Ticket", Theme.DANGER);
        cancelBtn.setPreferredSize(new Dimension(130, 34));
        searchRow.add(UIUtils.styledLabel("Search:"));
        searchRow.add(searchField);
        searchRow.add(cancelBtn);
        topRow.add(searchRow, BorderLayout.WEST);

        ticketsModel = new DefaultTableModel(
                new Object[]{"Ticket ID", "Train", "Route", "Date", "Class", "Seat", "Fare", "Booked On", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        ticketsTable = new JTable(ticketsModel);
        UIUtils.styleTable(ticketsTable);

        searchField.addCaretListener(e -> refreshMyTickets(searchField.getText()));
        cancelBtn.addActionListener(e -> {
            int row = ticketsTable.getSelectedRow();
            if (row == -1) {
                UIUtils.showError(this, "Please select a ticket to cancel.");
                return;
            }
            String ticketId = (String) ticketsModel.getValueAt(row, 0);
            if (!UIUtils.confirm(this, "Cancel ticket " + ticketId + "?")) return;
            boolean ok = ticketService.cancelTicket(ticketId);
            if (ok) {
                UIUtils.showSuccess(this, "Ticket cancelled successfully.");
                refreshMyTickets(searchField.getText());
            } else {
                UIUtils.showError(this, "This ticket is already cancelled or not found.");
            }
        });

        panel.add(topRow, BorderLayout.NORTH);
        panel.add(UIUtils.styledScroll(ticketsTable), BorderLayout.CENTER);

        refreshMyTickets("");
        setContent(panel, "My Tickets");
    }

    private void refreshMyTickets(String keyword) {
        ticketsModel.setRowCount(0);
        List<Ticket> all = ticketService.getTicketsForPassenger(user.getUsername());
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        for (Ticket t : all) {
            if (!k.isEmpty() && !t.getTicketId().toLowerCase().contains(k)
                    && !t.getTrainName().toLowerCase().contains(k)
                    && !t.getStatus().toLowerCase().contains(k)) continue;
            ticketsModel.addRow(new Object[]{
                    t.getTicketId(), t.getTrainName(), t.getRoute(), t.getJourneyDate(),
                    t.getSeatClass(), t.getSeatNumber(), String.format("Rs. %.2f", t.getFare()),
                    t.getBookedOn(), t.getStatus()
            });
        }
    }

    // ── PROFILE ──
    private void showProfile() {
        JPanel panel = new JPanel(null);
        panel.setBackground(Theme.BG);

        JPanel card = UIUtils.sectionPanel("My Profile");
        card.setBounds(0, 0, 420, 420);

        JTextField nameField = UIUtils.styledField("Full name");
        nameField.setText(user.getName());
        JTextField emailField = UIUtils.styledField("Email");
        emailField.setText(user.getEmail());
        JTextField phoneField = UIUtils.styledField("Phone");
        phoneField.setText(user.getPhone());
        JPasswordField passField = UIUtils.styledPassField();

        JPanel form = new JPanel();
        form.setBackground(Theme.CARD);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));

        form.add(UIUtils.styledLabel("Username (cannot be changed)"));
        JTextField unameField = UIUtils.styledField("");
        unameField.setText(user.getUsername());
        unameField.setEditable(false);
        unameField.setMaximumSize(new Dimension(360, 36));
        form.add(unameField);
        form.add(Box.createVerticalStrut(12));

        form.add(UIUtils.styledLabel("Full Name"));
        nameField.setMaximumSize(new Dimension(360, 36));
        form.add(nameField);
        form.add(Box.createVerticalStrut(12));

        form.add(UIUtils.styledLabel("Email"));
        emailField.setMaximumSize(new Dimension(360, 36));
        form.add(emailField);
        form.add(Box.createVerticalStrut(12));

        form.add(UIUtils.styledLabel("Phone"));
        phoneField.setMaximumSize(new Dimension(360, 36));
        form.add(phoneField);
        form.add(Box.createVerticalStrut(12));

        form.add(UIUtils.styledLabel("New Password (leave blank to keep current)"));
        passField.setMaximumSize(new Dimension(360, 36));
        form.add(passField);
        form.add(Box.createVerticalStrut(20));

        RoundedButton saveBtn = new RoundedButton("Save Changes", Theme.PRIMARY);
        saveBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        saveBtn.setMaximumSize(new Dimension(360, 40));
        saveBtn.addActionListener(e -> {
            if (!UIUtils.isValidEmail(emailField.getText().trim())) {
                UIUtils.showError(this, "Please enter a valid email.");
                return;
            }
            if (!UIUtils.isValidPhone(phoneField.getText().trim())) {
                UIUtils.showError(this, "Please enter a valid phone number.");
                return;
            }
            boolean ok = authService.updatePassengerProfile(user.getUsername(),
                    nameField.getText().trim(), phoneField.getText().trim(),
                    emailField.getText().trim(), new String(passField.getPassword()));
            if (ok) {
                user = authService.searchByUsername(user.getUsername());
                UIUtils.showSuccess(this, "Profile updated successfully.");
                passField.setText("");
            } else {
                UIUtils.showError(this, "Could not update profile.");
            }
        });
        form.add(saveBtn);

        card.add(form, BorderLayout.CENTER);
        panel.add(card);
        setContent(panel, "My Profile");
    }
}