package com.railwayreservation.ui;

import com.railwayreservation.model.Ticket;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Displays a printable-style receipt for a confirmed ticket booking.
 * Uses Ticket.getDetails() (Printable interface) to render the summary.
 */
public class TicketReceiptFrame extends JFrame {

    public TicketReceiptFrame(Ticket ticket) {
        setTitle("Booking Receipt");
        setSize(420, 480);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.BG);
        root.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.PRIMARY, 2),
                new EmptyBorder(20, 24, 20, 24)));

        JLabel header = new JLabel("Ticket Confirmed");
        header.setFont(Theme.FONT_TITLE);
        header.setForeground(Theme.PRIMARY_D);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Railway Reservation System");
        sub.setFont(Theme.FONT_SMALL);
        sub.setForeground(Theme.SUBTEXT);
        sub.setAlignmentX(Component.LEFT_ALIGNMENT);
        sub.setBorder(new EmptyBorder(2, 0, 16, 0));

        card.add(header);
        card.add(sub);
        card.add(new JSeparator());
        card.add(Box.createVerticalStrut(12));

        for (String line : ticket.getDetails().split("\n")) {
            String[] parts = line.split(":", 2);
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(Theme.CARD);
            row.setAlignmentX(Component.LEFT_ALIGNMENT);
            row.setMaximumSize(new Dimension(400, 26));
            JLabel keyLbl = new JLabel(parts.length > 0 ? parts[0].trim() : "");
            keyLbl.setFont(Theme.FONT_LABEL);
            keyLbl.setForeground(Theme.SUBTEXT);
            JLabel valLbl = new JLabel(parts.length > 1 ? parts[1].trim() : "");
            valLbl.setFont(Theme.FONT_BODY);
            valLbl.setForeground(Theme.TEXT);
            row.add(keyLbl, BorderLayout.WEST);
            row.add(valLbl, BorderLayout.EAST);
            card.add(row);
            card.add(Box.createVerticalStrut(6));
        }

        card.add(Box.createVerticalStrut(12));
        JLabel footer = new JLabel("Please arrive 30 minutes before departure.");
        footer.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        footer.setForeground(Theme.SUBTEXT);
        footer.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(footer);

        card.add(Box.createVerticalStrut(16));
        RoundedButton closeBtn = new RoundedButton("Close", Theme.PRIMARY);
        closeBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        closeBtn.setMaximumSize(new Dimension(400, 38));
        closeBtn.addActionListener(e -> dispose());
        card.add(closeBtn);

        root.add(card, BorderLayout.CENTER);
        add(root);
        setVisible(true);
    }
}