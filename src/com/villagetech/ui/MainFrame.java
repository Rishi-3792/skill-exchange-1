package com.villagetech.ui;

import com.villagetech.util.UITheme;

import javax.swing.*;
import java.awt.*;

/**
 * Top-level window. Uses a CardLayout to swap between
 * the login screen and the main dashboard.
 */
public class MainFrame extends JFrame {

    public static final String CARD_LOGIN     = "login";
    public static final String CARD_DASHBOARD = "dashboard";

    private final CardLayout cards  = new CardLayout();
    private final JPanel     root   = new JPanel(cards);

    public MainFrame() {
        super("Gaon Sewa — Village Skill Exchange");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 720);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG);

        root.setBackground(UITheme.BG);
        root.add(new LoginPanel(this),     CARD_LOGIN);
        // dashboard is built lazily after login so it can read Session
        setContentPane(root);
        show(CARD_LOGIN);
    }

    public void show(String card) {
        if (CARD_DASHBOARD.equals(card)) {
            // rebuild each time so it reflects the fresh session
            for (Component c : root.getComponents()) {
                if (CARD_DASHBOARD.equals(c.getName())) root.remove(c);
            }
            DashboardPanel dash = new DashboardPanel(this);
            dash.setName(CARD_DASHBOARD);
            root.add(dash, CARD_DASHBOARD);
        }
        cards.show(root, card);
        revalidate();
        repaint();
    }
}
