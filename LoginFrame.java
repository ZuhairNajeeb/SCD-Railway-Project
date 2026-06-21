package com.railwayreservation.ui;

import com.railwayreservation.model.Admin;
import com.railwayreservation.model.Passenger;
import com.railwayreservation.model.User;
import com.railwayreservation.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Login System (required feature). Authenticates against both Admin and
 * Passenger accounts, then routes to the correct dashboard (Polymorphism:
 * AuthService.login() returns User, actual runtime type decides routing).
 */
public class LoginFrame extends JFrame {

    private JTextField     userField;
    private JPasswordField passField;
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Railway Reservation System");
        setSize(900, 580);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new GridLayout(1, 2));
        root.add(buildLeftPanel());
        root.add(buildRightPanel());
        add(root);
        setVisible(true);
    }

    private JPanel buildLeftPanel() {
        JPanel p = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, new Color(13, 71, 161),
                        getWidth(), getHeight(), new Color(8, 35, 80));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // Train glyph drawn with shapes (no emoji font dependency)
        JPanel trainIcon = new TrainIconPanel();
        trainIcon.setBounds(0, 75, 450, 90);

        JLabel title = new JLabel("Railway Reservation", SwingConstants.CENTER);
        title.setBounds(0, 175, 450, 40);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel title2 = new JLabel("System", SwingConstants.CENTER);
        title2.setBounds(0, 210, 450, 34);
        title2.setForeground(new Color(144, 202, 249));
        title2.setFont(new Font("Segoe UI", Font.BOLD, 26));

        JLabel sub = new JLabel("Travel smarter, book faster", SwingConstants.CENTER);
        sub.setBounds(0, 252, 450, 25);
        sub.setForeground(new Color(186, 208, 230));
        sub.setFont(Theme.FONT_BODY);

        String[] features = {
                "Search & Book Train Tickets",
                "Choose Seat Class & Quantity",
                "Manage Your Reservations",
                "Admin Train Management"
        };
        int y = 300;
        for (String feat : features) {
            JLabel fl = new JLabel("•  " + feat, SwingConstants.CENTER);
            fl.setBounds(0, y, 450, 24);
            fl.setForeground(new Color(200, 220, 240));
            fl.setFont(Theme.FONT_BODY);
            p.add(fl);
            y += 30;
        }

        p.add(trainIcon);
        p.add(title);
        p.add(title2);
        p.add(sub);
        return p;
    }

    private JPanel buildRightPanel() {
        JPanel p = new JPanel(null);
        p.setBackground(Theme.BG);

        JPanel card = new JPanel(null);
        card.setBackground(Theme.CARD);
        card.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        card.setBounds(50, 60, 350, 460);

        JLabel titleLbl = new JLabel("Welcome Back");
        titleLbl.setBounds(30, 30, 290, 32);
        titleLbl.setForeground(Theme.TEXT);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JLabel subLbl = new JLabel("Sign in to your account");
        subLbl.setBounds(30, 62, 290, 20);
        subLbl.setForeground(Theme.SUBTEXT);
        subLbl.setFont(Theme.FONT_SMALL);

        JLabel userLbl = UIUtils.styledLabel("Username");
        userLbl.setBounds(30, 105, 290, 18);
        userField = UIUtils.styledField("Enter username");
        userField.setBounds(30, 125, 290, 36);

        JLabel passLbl = UIUtils.styledLabel("Password");
        passLbl.setBounds(30, 175, 290, 18);
        passField = UIUtils.styledPassField();
        passField.setBounds(30, 195, 290, 36);

        RoundedButton loginBtn = new RoundedButton("Sign In", Theme.PRIMARY);
        loginBtn.setBounds(30, 255, 290, 40);
        loginBtn.addActionListener(e -> doLogin());

        passField.addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        });

        JLabel regLbl = new JLabel("Don't have an account?", SwingConstants.CENTER);
        regLbl.setBounds(30, 310, 290, 20);
        regLbl.setForeground(Theme.SUBTEXT);
        regLbl.setFont(Theme.FONT_SMALL);

        RoundedButton regBtn = new RoundedButton("Register", Color.WHITE);
        regBtn.setBounds(30, 335, 290, 36);
        regBtn.setForeground(Theme.PRIMARY);
        regBtn.setColors(Color.WHITE, Theme.CARD_HOVER);
        regBtn.setBorderPainted(true);
        regBtn.addActionListener(e -> { dispose(); new RegisterFrame(); });

        JLabel hint = new JLabel("Admin demo: admin / admin123", SwingConstants.CENTER);
        hint.setBounds(20, 395, 310, 16);
        hint.setForeground(new Color(150, 165, 185));
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 10));

        card.add(titleLbl); card.add(subLbl);
        card.add(userLbl);  card.add(userField);
        card.add(passLbl);  card.add(passField);
        card.add(loginBtn);
        card.add(regLbl);   card.add(regBtn);
        card.add(hint);

        p.add(card);
        return p;
    }

    private void doLogin() {
        String username = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (UIUtils.isEmpty(username, pass)) {
            UIUtils.showError(this, "Please enter both username and password.");
            return;
        }

        User user = authService.login(username, pass);
        if (user == null) {
            UIUtils.showError(this, "Invalid username or password. Please try again.");
            passField.setText("");
            return;
        }

        dispose();
        // Polymorphism: same login() call result, different dashboard based on actual type
        if (user instanceof Admin) {
            new AdminDashboard((Admin) user);
        } else if (user instanceof Passenger) {
            new PassengerDashboard((Passenger) user);
        }
    }

    /** Small custom-drawn train icon so we don't depend on emoji font glyphs. */
    private static class TrainIconPanel extends JPanel {
        TrainIconPanel() { setOpaque(false); }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int cx = getWidth() / 2;
            int top = 10;

            // Train body
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(cx - 45, top, 90, 55, 18, 18);
            g2.setColor(new Color(144, 202, 249));
            g2.fillRoundRect(cx - 45, top, 90, 55, 18, 18);

            // Windows
            g2.setColor(new Color(13, 71, 161));
            g2.fillRoundRect(cx - 35, top + 10, 24, 20, 6, 6);
            g2.fillRoundRect(cx - 5, top + 10, 24, 20, 6, 6);

            // Wheels
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - 35, top + 50, 16, 16);
            g2.fillOval(cx + 19, top + 50, 16, 16);

            // Front light
            g2.setColor(new Color(255, 213, 79));
            g2.fillOval(cx + 38, top + 22, 10, 10);

            g2.dispose();
        }
    }
}