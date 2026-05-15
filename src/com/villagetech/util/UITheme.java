package com.villagetech.util;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Centralised colours, fonts and component factory.
 * Keeping this in one place makes the app feel consistent
 * without pulling in an external look-and-feel library.
 */
public final class UITheme {

    public static final Color PRIMARY       = new Color(34, 139, 87);    // village green
    public static final Color PRIMARY_DARK  = new Color(22, 101, 64);
    public static final Color ACCENT        = new Color(217, 119, 6);    // terracotta
    public static final Color BG            = new Color(248, 246, 240);  // warm cream
    public static final Color CARD          = Color.WHITE;
    public static final Color TEXT          = new Color(33, 37, 41);
    public static final Color MUTED         = new Color(108, 117, 125);
    public static final Color BORDER        = new Color(222, 226, 230);

    public static final Font  H1    = new Font("SansSerif", Font.BOLD, 24);
    public static final Font  H2    = new Font("SansSerif", Font.BOLD, 18);
    public static final Font  H3    = new Font("SansSerif", Font.BOLD, 14);
    public static final Font  BODY  = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font  SMALL = new Font("SansSerif", Font.PLAIN, 11);

    private UITheme() {}

    public static JLabel title(String text) {
        JLabel l = new JLabel(text);
        l.setFont(H1);
        l.setForeground(PRIMARY_DARK);
        return l;
    }

    public static JLabel heading(String text) {
        JLabel l = new JLabel(text);
        l.setFont(H2);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SMALL);
        l.setForeground(MUTED);
        return l;
    }

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text);
        style(b, PRIMARY, Color.WHITE);
        return b;
    }

    public static JButton accentButton(String text) {
        JButton b = new JButton(text);
        style(b, ACCENT, Color.WHITE);
        return b;
    }

    public static JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(H3);
        b.setForeground(PRIMARY_DARK);
        b.setBackground(BG);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY, 1, true),
                new EmptyBorder(6, 14, 6, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private static void style(JButton b, Color bg, Color fg) {
        b.setFont(H3);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 18, 8, 18));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setBorderPainted(false);
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    public static Border padding(int v, int h) {
        return new EmptyBorder(v, h, v, h);
    }

    public static JTextField textField() {
        JTextField f = new JTextField();
        f.setFont(BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }

    public static JPasswordField passwordField() {
        JPasswordField f = new JPasswordField();
        f.setFont(BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        return f;
    }
}
