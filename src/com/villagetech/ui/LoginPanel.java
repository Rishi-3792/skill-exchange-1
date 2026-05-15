package com.villagetech.ui;

import com.villagetech.model.Trade;
import com.villagetech.model.Technician;
import com.villagetech.model.User;
import com.villagetech.service.DataStore;
import com.villagetech.service.Session;
import com.villagetech.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Login / register screen. Left side is a hero banner that
 * describes the platform; right side is the actual form.
 */
public class LoginPanel extends JPanel {

    private final MainFrame frame;

    public LoginPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new GridLayout(1, 2));
        setBackground(UITheme.BG);
        add(buildHero());
        add(buildForm());
    }

    /* --------------------------- hero --------------------------- */

    private JComponent buildHero() {
        JPanel p = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, UITheme.PRIMARY_DARK,
                        0, getHeight(), UITheme.PRIMARY);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(new EmptyBorder(60, 50, 40, 50));

        JLabel logo = new JLabel("\uD83C\uDFD8\uFE0F  Gaon Sewa");
        logo.setFont(new Font("SansSerif", Font.BOLD, 30));
        logo.setForeground(Color.WHITE);

        JLabel tag = new JLabel("<html>Connecting village hands.<br>Building rural livelihoods.</html>");
        tag.setFont(new Font("SansSerif", Font.PLAIN, 16));
        tag.setForeground(new Color(255, 255, 255, 220));
        tag.setBorder(new EmptyBorder(18, 0, 30, 0));

        p.add(logo);
        p.add(tag);
        p.add(featureLine("\u2713  Find plumbers, electricians, carpenters nearby"));
        p.add(featureLine("\u2713  Post a job and get quick help from your village"));
        p.add(featureLine("\u2713  Barter skills — no cash needed"));
        p.add(featureLine("\u2713  Transparent rates and trusted ratings"));
        p.add(Box.createVerticalGlue());

        JLabel footer = new JLabel("A platform for the rural economy.");
        footer.setForeground(new Color(255, 255, 255, 180));
        footer.setFont(UITheme.SMALL);
        p.add(footer);

        return p;
    }

    private JLabel featureLine(String text) {
        JLabel l = new JLabel(text);
        l.setForeground(Color.WHITE);
        l.setFont(new Font("SansSerif", Font.PLAIN, 14));
        l.setBorder(new EmptyBorder(6, 0, 6, 0));
        return l;
    }

    /* --------------------------- form --------------------------- */

    private JComponent buildForm() {
        JPanel wrap = new JPanel(new GridBagLayout());
        wrap.setBackground(UITheme.BG);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.H3);
        tabs.setBackground(UITheme.BG);
        tabs.addTab("Sign In",  loginForm());
        tabs.addTab("Register", registerForm());

        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(400, 520));

        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.add(UITheme.title("Welcome back"));
        header.add(Box.createVerticalStrut(4));
        header.add(UITheme.muted("Sign in to continue, or register as a new user."));
        header.setBorder(new EmptyBorder(0, 0, 14, 0));

        card.add(header, BorderLayout.NORTH);
        card.add(tabs,   BorderLayout.CENTER);

        wrap.add(card);
        return wrap;
    }

    private JComponent loginForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.CARD);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.gridx = 0;
        gc.weightx = 1;

        JTextField phone = UITheme.textField();
        JPasswordField pwd = UITheme.passwordField();

        gc.gridy = 0; p.add(label("Phone number"), gc);
        gc.gridy = 1; p.add(phone, gc);
        gc.gridy = 2; p.add(label("Password"),  gc);
        gc.gridy = 3; p.add(pwd, gc);

        JLabel msg = UITheme.muted(" ");
        msg.setForeground(UITheme.ACCENT);
        gc.gridy = 4; p.add(msg, gc);

        JButton signIn = UITheme.primaryButton("Sign In");
        gc.gridy = 5; gc.insets = new Insets(14, 0, 6, 0); p.add(signIn, gc);

        JLabel hint = UITheme.muted(
                "Try: 9000000001 / pass  (customer)  or  9111100001 / pass  (technician)");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        gc.gridy = 6; p.add(hint, gc);

        signIn.addActionListener(e -> {
            User u = DataStore.get().login(phone.getText().trim(), new String(pwd.getPassword()));
            if (u == null) { msg.setText("Invalid phone or password."); return; }
            Session.set(u);
            frame.show(MainFrame.CARD_DASHBOARD);
        });

        return p;
    }

    private JComponent registerForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.CARD);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 0, 4, 0);
        gc.gridx = 0; gc.weightx = 1;

        JTextField name    = UITheme.textField();
        JTextField phone   = UITheme.textField();
        JTextField village = UITheme.textField();
        JPasswordField pwd = UITheme.passwordField();

        JComboBox<String> role = new JComboBox<>(new String[] {"Customer", "Technician"});
        role.setFont(UITheme.BODY);

        JComboBox<Trade>  trade = new JComboBox<>(Trade.values());
        trade.setFont(UITheme.BODY);
        JTextField rate  = UITheme.textField();
        JTextField years = UITheme.textField();

        JPanel techExtras = new JPanel(new GridLayout(0, 1, 0, 6));
        techExtras.setOpaque(false);
        techExtras.add(label("Trade"));        techExtras.add(trade);
        techExtras.add(label("Years of experience"));  techExtras.add(years);
        techExtras.add(label("Day rate (₹)")); techExtras.add(rate);
        techExtras.setVisible(false);

        role.addActionListener(e ->
                techExtras.setVisible("Technician".equals(role.getSelectedItem())));

        int y = 0;
        gc.gridy = y++; p.add(label("Full name"), gc);
        gc.gridy = y++; p.add(name, gc);
        gc.gridy = y++; p.add(label("Phone"),     gc);
        gc.gridy = y++; p.add(phone, gc);
        gc.gridy = y++; p.add(label("Village"),   gc);
        gc.gridy = y++; p.add(village, gc);
        gc.gridy = y++; p.add(label("Password"),  gc);
        gc.gridy = y++; p.add(pwd, gc);
        gc.gridy = y++; p.add(label("I am a"),    gc);
        gc.gridy = y++; p.add(role, gc);
        gc.gridy = y++; p.add(techExtras, gc);

        JLabel msg = UITheme.muted(" ");
        msg.setForeground(UITheme.ACCENT);
        gc.gridy = y++; p.add(msg, gc);

        JButton submit = UITheme.primaryButton("Create account");
        gc.gridy = y++; gc.insets = new Insets(10, 0, 4, 0); p.add(submit, gc);

        submit.addActionListener(e -> {
            if (name.getText().trim().isEmpty()
             || phone.getText().trim().isEmpty()
             || village.getText().trim().isEmpty()
             || pwd.getPassword().length == 0) {
                msg.setText("Please fill all fields.");
                return;
            }
            try {
                String id = "U" + System.currentTimeMillis();
                User created;
                if ("Technician".equals(role.getSelectedItem())) {
                    int y2 = parseInt(years.getText(), 0);
                    int r2 = parseInt(rate.getText(),  400);
                    created = new Technician(id, name.getText().trim(),
                            phone.getText().trim(), village.getText().trim(),
                            new String(pwd.getPassword()),
                            (Trade) trade.getSelectedItem(),
                            y2, r2, 4.0, 0,
                            "New technician on Gaon Sewa.");
                } else {
                    created = new User(id, name.getText().trim(),
                            phone.getText().trim(), village.getText().trim(),
                            new String(pwd.getPassword()), User.Role.CUSTOMER);
                }
                DataStore.get().register(created);
                Session.set(created);
                frame.show(MainFrame.CARD_DASHBOARD);
            } catch (IllegalArgumentException ex) {
                msg.setText(ex.getMessage());
            }
        });

        return p;
    }

    private static int parseInt(String s, int fallback) {
        try { return Integer.parseInt(s.trim()); } catch (Exception e) { return fallback; }
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.H3);
        l.setForeground(UITheme.TEXT);
        return l;
    }
}
