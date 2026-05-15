package com.villagetech.ui;

import com.villagetech.model.ServiceRequest;
import com.villagetech.model.Technician;
import com.villagetech.model.User;
import com.villagetech.service.DataStore;
import com.villagetech.service.Session;
import com.villagetech.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * For customers: shows the jobs they have posted.
 * For technicians: shows a summary dashboard of their profile + open jobs.
 */
public class MyActivityPanel extends JPanel {

    public MyActivityPanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        User u = Session.current();
        if (u.role() == User.Role.TECHNICIAN) buildTechnicianDashboard((Technician) u);
        else                                  buildCustomerDashboard(u);
    }

    /* --------------------------- customer --------------------------- */

    private void buildCustomerDashboard(User u) {
        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(UITheme.title("My requests"));
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(UITheme.muted("Every job you have posted on Gaon Sewa."));
        add(titleGroup, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        List<ServiceRequest> mine = DataStore.get().requestsBy(u.id());
        if (mine.isEmpty()) {
            JLabel empty = new JLabel("You have not posted any requests yet. "
                    + "Open \"Post a Job\" from the left menu.");
            empty.setFont(UITheme.BODY);
            empty.setForeground(UITheme.MUTED);
            list.add(empty);
        } else {
            for (ServiceRequest r : mine) list.add(buildRequestCard(r));
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JComponent buildRequestCard(ServiceRequest r) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(10, 6));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JLabel title = new JLabel(r.trade().icon() + "  " + r.title());
        title.setFont(UITheme.H2);

        JLabel status = new JLabel(r.status().name());
        status.setFont(UITheme.SMALL);
        status.setOpaque(true);
        status.setBorder(new EmptyBorder(4, 10, 4, 10));
        switch (r.status()) {
            case OPEN:     status.setBackground(new Color(230, 244, 236));
                           status.setForeground(UITheme.PRIMARY_DARK); break;
            case ASSIGNED: status.setBackground(new Color(255, 241, 220));
                           status.setForeground(UITheme.ACCENT); break;
            case DONE:     status.setBackground(new Color(222, 226, 230));
                           status.setForeground(UITheme.TEXT); break;
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title,  BorderLayout.WEST);
        top.add(status, BorderLayout.EAST);

        JLabel desc = new JLabel("<html><div style='width:640px;color:#495057'>"
                + r.description() + "</div></html>");
        desc.setFont(UITheme.BODY);

        JLabel meta = new JLabel("Budget ₹" + r.budgetRupees() +
                "  ·  " + r.village() + "  ·  posted " + r.postedOn());
        meta.setFont(UITheme.SMALL);
        meta.setForeground(UITheme.MUTED);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(desc);
        body.add(Box.createVerticalStrut(4));
        body.add(meta);

        card.add(top,  BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 0, 10, 0));
        wrap.add(card);
        return wrap;
    }

    /* --------------------------- technician --------------------------- */

    private void buildTechnicianDashboard(Technician t) {
        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(UITheme.title("My dashboard"));
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(UITheme.muted("Your profile and relevant job activity."));
        add(titleGroup, BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);

        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("Trade",       t.trade().label()));
        stats.add(statCard("Rating",      String.format("\u2605 %.1f", t.rating())));
        stats.add(statCard("Jobs done",   String.valueOf(t.jobsDone())));
        stats.add(statCard("Day rate",    "\u20B9" + t.dayRateRupees()));

        JPanel profile = UITheme.card();
        profile.setLayout(new BorderLayout(10, 8));
        JLabel who = new JLabel(t.name() + "  ·  " + t.village());
        who.setFont(UITheme.H2);
        JLabel bio = new JLabel("<html><div style='width:700px;color:#495057'>"
                + t.bio() + "</div></html>");
        bio.setFont(UITheme.BODY);
        profile.add(who, BorderLayout.NORTH);
        profile.add(bio, BorderLayout.CENTER);

        List<ServiceRequest> relevant = DataStore.get().requestsFor(t.trade());
        JPanel jobs = UITheme.card();
        jobs.setLayout(new BorderLayout(0, 8));
        JLabel jobsTitle = UITheme.heading("Open jobs for " + t.trade().label() + "s");
        jobs.add(jobsTitle, BorderLayout.NORTH);

        JPanel jobsList = new JPanel();
        jobsList.setOpaque(false);
        jobsList.setLayout(new BoxLayout(jobsList, BoxLayout.Y_AXIS));
        if (relevant.isEmpty()) {
            JLabel empty = new JLabel("No open jobs right now.");
            empty.setForeground(UITheme.MUTED);
            empty.setFont(UITheme.BODY);
            jobsList.add(empty);
        } else {
            for (ServiceRequest r : relevant) jobsList.add(miniJobRow(r));
        }
        jobs.add(jobsList, BorderLayout.CENTER);

        center.add(stats,   BorderLayout.NORTH);
        JPanel below = new JPanel(new BorderLayout(0, 14));
        below.setOpaque(false);
        below.add(profile, BorderLayout.NORTH);
        below.add(jobs,    BorderLayout.CENTER);
        center.add(below, BorderLayout.CENTER);

        add(center, BorderLayout.CENTER);
    }

    private JComponent statCard(String label, String value) {
        JPanel card = UITheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel l = new JLabel(label);
        l.setFont(UITheme.SMALL);
        l.setForeground(UITheme.MUTED);
        JLabel v = new JLabel(value);
        v.setFont(new Font("SansSerif", Font.BOLD, 20));
        v.setForeground(UITheme.PRIMARY_DARK);
        card.add(l);
        card.add(Box.createVerticalStrut(4));
        card.add(v);
        return card;
    }

    private JComponent miniJobRow(ServiceRequest r) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(6, 0, 6, 0));

        JLabel left = new JLabel("<html><b>" + r.title() + "</b>  "
                + "<span style='color:#6c757d'>· " + r.village()
                + " · by " + r.customerName() + "</span></html>");
        left.setFont(UITheme.BODY);

        JLabel right = new JLabel("\u20B9" + r.budgetRupees());
        right.setFont(UITheme.H3);
        right.setForeground(UITheme.ACCENT);

        row.add(left,  BorderLayout.WEST);
        row.add(right, BorderLayout.EAST);
        return row;
    }
}
