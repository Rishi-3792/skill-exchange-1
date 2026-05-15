package com.villagetech.ui;

import com.villagetech.model.User;
import com.villagetech.service.Session;
import com.villagetech.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * The main shell after login. A side navigation on the left
 * switches between Browse, Post Job, Barter and My Activity views.
 */
public class DashboardPanel extends JPanel {

    private final MainFrame  frame;
    private final JPanel     content = new JPanel(new CardLayout());
    private final JButton[]  navButtons;

    public DashboardPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout());
        setBackground(UITheme.BG);

        User u = Session.current();
        boolean isTech = u.role() == User.Role.TECHNICIAN;

        // build cards
        content.setBackground(UITheme.BG);
        content.setBorder(new EmptyBorder(18, 18, 18, 18));

        content.add(new BrowseTechniciansPanel(),          "browse");
        content.add(new PostRequestPanel(),                "post");
        content.add(new BarterBoardPanel(),                "barter");
        content.add(new MyActivityPanel(),                 "mine");

        navButtons = new JButton[] {
                navItem("Browse Technicians", "browse"),
                navItem(isTech ? "Job Board" : "Post a Job", "post"),
                navItem("Skill Barter", "barter"),
                navItem(isTech ? "My Dashboard" : "My Requests", "mine"),
        };

        add(buildSidebar(),    BorderLayout.WEST);
        add(buildTopBar(),     BorderLayout.NORTH);
        add(content,           BorderLayout.CENTER);

        showCard("browse");
    }

    /* --------------------------- chrome --------------------------- */

    private JComponent buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.CARD);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER),
                new EmptyBorder(12, 22, 12, 22)));

        User u = Session.current();
        JLabel greeting = new JLabel("Namaste, " + u.name());
        greeting.setFont(UITheme.H2);
        greeting.setForeground(UITheme.PRIMARY_DARK);

        JLabel meta = new JLabel("  ·  " + u.village() + "  ·  " +
                (u.role() == User.Role.TECHNICIAN ? "Technician" : "Customer"));
        meta.setFont(UITheme.BODY);
        meta.setForeground(UITheme.MUTED);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        left.setOpaque(false);
        left.add(greeting);
        left.add(meta);

        JButton logout = UITheme.ghostButton("Sign out");
        logout.addActionListener(e -> {
            Session.clear();
            frame.show(MainFrame.CARD_LOGIN);
        });

        bar.add(left, BorderLayout.WEST);
        bar.add(logout, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(UITheme.PRIMARY_DARK);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(new EmptyBorder(22, 16, 22, 16));

        JLabel brand = new JLabel("\uD83C\uDFD8\uFE0F  Gaon Sewa");
        brand.setFont(new Font("SansSerif", Font.BOLD, 20));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        brand.setBorder(new EmptyBorder(0, 4, 22, 0));
        side.add(brand);

        for (JButton b : navButtons) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            side.add(b);
            side.add(Box.createVerticalStrut(6));
        }
        side.add(Box.createVerticalGlue());

        JLabel help = new JLabel("<html><div style='color:#cfe7d8'>Need help?<br>Call 1800-GAON-SEWA</div></html>");
        help.setFont(UITheme.SMALL);
        help.setAlignmentX(Component.LEFT_ALIGNMENT);
        side.add(help);
        return side;
    }

    private JButton navItem(String label, String card) {
        JButton b = new JButton(label);
        b.setFont(UITheme.H3);
        b.setForeground(Color.WHITE);
        b.setBackground(UITheme.PRIMARY_DARK);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setBorder(new EmptyBorder(10, 12, 10, 12));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> showCard(card));

        b.getModel().addChangeListener(e -> {
            if (b.getModel().isRollover()) {
                b.setBackground(UITheme.PRIMARY);
            } else if (!Boolean.TRUE.equals(b.getClientProperty("active"))) {
                b.setBackground(UITheme.PRIMARY_DARK);
            }
        });
        return b;
    }

    private void showCard(String card) {
        ((CardLayout) content.getLayout()).show(content, card);
        int idx = indexOf(card);
        for (int i = 0; i < navButtons.length; i++) {
            boolean active = i == idx;
            navButtons[i].putClientProperty("active", active);
            navButtons[i].setBackground(active ? UITheme.ACCENT : UITheme.PRIMARY_DARK);
        }
    }

    private int indexOf(String card) {
        switch (card) {
            case "browse": return 0;
            case "post":   return 1;
            case "barter": return 2;
            case "mine":   return 3;
            default:       return 0;
        }
    }
}
