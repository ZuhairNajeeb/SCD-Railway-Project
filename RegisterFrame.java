package com.railwayreservation.ui;

import com.railwayreservation.model.Passenger;
import com.railwayreservation.service.AuthService;

import javax.swing.*;
import java.awt.*;

/**
 * Passenger registration window. Validates all fields before creating
 * the account (Input Validation requirement).
 */
public class RegisterFrame extends JFrame {

    private JTextField userField, nameField, emailField, phoneField, cnicField;
    private JPasswordField passField;
    private final AuthService authService = new AuthService();

    public RegisterFrame() {
        setTitle("Create Account - Railway Reservation System");
        setSize(460, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(Theme.BG);
        add(root);

        JLabel title = UIUtils.titleLabel("Passenger Sign Up");
        title.setBounds(30, 25, 380, 32);

        JLabel sub = new JLabel("Create your account to start booking");
        sub.setBounds(30, 58, 380, 20);
        sub.setForeground(Theme.SUBTEXT);
        sub.setFont(Theme.FONT_SMALL);

        int y = 95;
        JLabel userLbl = UIUtils.styledLabel("Username");
        userLbl.setBounds(30, y, 380, 18);
        userField = UIUtils.styledField("Choose a username");
        userField.setBounds(30, y + 20, 380, 36);

        y += 65;
        JLabel nameLbl = UIUtils.styledLabel("Full Name");
        nameLbl.setBounds(30, y, 380, 18);
        nameField = UIUtils.styledField("Your full name");
        nameField.setBounds(30, y + 20, 380, 36);

        y += 65;
        JLabel emailLbl = UIUtils.styledLabel("Email Address");
        emailLbl.setBounds(30, y, 380, 18);
        emailField = UIUtils.styledField("name@example.com");
        emailField.setBounds(30, y + 20, 380, 36);

        y += 65;
        JLabel phoneLbl = UIUtils.styledLabel("Phone Number");
        phoneLbl.setBounds(30, y, 380, 18);
        phoneField = UIUtils.styledField("03XX-XXXXXXX");
        phoneField.setBounds(30, y + 20, 380, 36);

        y += 65;
        JLabel cnicLbl = UIUtils.styledLabel("CNIC");
        cnicLbl.setBounds(30, y, 380, 18);
        cnicField = UIUtils.styledField("XXXXX-XXXXXXX-X");
        cnicField.setBounds(30, y + 20, 380, 36);

        y += 65;
        JLabel passLbl = UIUtils.styledLabel("Password (min 6 characters)");
        passLbl.setBounds(30, y, 380, 18);
        passField = UIUtils.styledPassField();
        passField.setBounds(30, y + 20, 380, 36);

        y += 70;
        RoundedButton registerBtn = new RoundedButton("Create Account", Theme.PRIMARY);
        registerBtn.setBounds(30, y, 380, 42);
        registerBtn.addActionListener(e -> doRegister());

        y += 55;
        RoundedButton backBtn = new RoundedButton("Back to Login", Color.WHITE);
        backBtn.setForeground(Theme.PRIMARY);
        backBtn.setColors(Color.WHITE, Theme.CARD_HOVER);
        backBtn.setBorderPainted(true);
        backBtn.setBounds(30, y, 380, 38);
        backBtn.addActionListener(e -> { dispose(); new LoginFrame(); });

        root.add(title); root.add(sub);
        root.add(userLbl); root.add(userField);
        root.add(nameLbl); root.add(nameField);
        root.add(emailLbl); root.add(emailField);
        root.add(phoneLbl); root.add(phoneField);
        root.add(cnicLbl); root.add(cnicField);
        root.add(passLbl); root.add(passField);
        root.add(registerBtn);
        root.add(backBtn);

        setVisible(true);
    }

    private void doRegister() {
        String username = userField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        String cnic = cnicField.getText().trim();
        String pass = new String(passField.getPassword());

        if (UIUtils.isEmpty(username, name, email, phone, cnic, pass)) {
            UIUtils.showError(this, "Please fill in all fields.");
            return;
        }
        if (!UIUtils.isValidEmail(email)) {
            UIUtils.showError(this, "Please enter a valid email address.");
            return;
        }
        if (!UIUtils.isValidPhone(phone)) {
            UIUtils.showError(this, "Please enter a valid phone number (e.g. 0300-1234567).");
            return;
        }
        if (!UIUtils.isValidCnic(cnic)) {
            UIUtils.showError(this, "CNIC must be in format 12345-1234567-1");
            return;
        }
        if (pass.length() < 6) {
            UIUtils.showError(this, "Password must be at least 6 characters long.");
            return;
        }

        Passenger p = new Passenger(username, pass, name, email, phone, cnic);
        boolean ok = authService.register(p);
        if (!ok) {
            UIUtils.showError(this, "Username already taken. Please choose another.");
            return;
        }

        UIUtils.showSuccess(this, "Account created successfully! You can now log in.");
        dispose();
        new LoginFrame();
    }
}