package com.railwayreservation.ui;

import java.awt.*;

/**
 * Central visual theme for the Railway Reservation System.
 * Blue & White color palette, applied consistently across every screen.
 */
public class Theme {

    // ── Core palette: Blue & White ──
    public static final Color BG          = new Color(244, 248, 253); // app background (near-white, faint blue)
    public static final Color SIDEBAR     = new Color(13, 59, 102);   // deep navy-blue sidebar
    public static final Color SIDEBAR_HOVER = new Color(22, 80, 135);
    public static final Color CARD        = new Color(255, 255, 255); // white cards
    public static final Color CARD_HOVER  = new Color(235, 244, 253);
    public static final Color PRIMARY     = new Color(25, 118, 210);  // bright blue (buttons, links)
    public static final Color PRIMARY_D   = new Color(13, 71, 161);   // darker blue (hover/active)
    public static final Color SUCCESS     = new Color(46, 125, 50);
    public static final Color DANGER      = new Color(198, 40, 40);
    public static final Color WARNING     = new Color(245, 124, 0);
    public static final Color INFO        = new Color(2, 119, 189);

    public static final Color TEXT        = new Color(17, 34, 51);    // near-black on white
    public static final Color TEXT_ON_DARK = new Color(255, 255, 255);
    public static final Color SUBTEXT     = new Color(96, 116, 140);
    public static final Color SUBTEXT_ON_DARK = new Color(186, 208, 230);
    public static final Color BORDER      = new Color(208, 224, 240);
    public static final Color INPUT_BG    = new Color(255, 255, 255);
    public static final Color BOOKED_SEAT = new Color(198, 40, 40);
    public static final Color FREE_SEAT   = new Color(25, 118, 210);
    public static final Color SELECTED    = new Color(13, 71, 161);
    public static final Color STRIPE      = new Color(232, 241, 250); // alternating row color

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_H2      = new Font("Segoe UI", Font.BOLD,  16);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BTN     = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN, 12);
    public static final Font FONT_BIG     = new Font("Segoe UI", Font.BOLD,  28);

    public static final int RADIUS        = 12;
    public static final int RADIUS_SM     = 8;
}