package com.villagetech.ui;

import com.villagetech.model.ServiceRequest;
import com.villagetech.model.Trade;
import com.villagetech.model.User;
import com.villagetech.service.DataStore;
import com.villagetech.service.Session;
import com.villagetech.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Customers use this to post a new job.
 * Technicians see the same panel but in "job board" mode —
 * a read-only list of open requests filtered to their trade.
 */
public class PostRequestPanel extends JPanel {

    private final boolean technicianView;

    public PostRequestPanel() {
        User u = Session.current();
        this.technicianView = u.role() == User.Role.TECHNICIAN;

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        if (technicianView) {
            buildTechnicianView();
        } else {
            buildCustomerView();
        }
    }

    /* --------------------------- customer: post a job --------------------------- */

    private void buildCustomerView() {
        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(UITheme.title("Post a service request"));
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(UITheme.muted("Describe the work. Local technicians will see it and reach out."));
        add(titleGroup, BorderLayout.NORTH);

        JPanel form = UITheme.card();
        form.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 0);
        gc.gridx = 0; gc.weightx = 1;

        JComboBox<Trade> trade = new JComboBox<>(Trade.values());
        trade.setFont(UITheme.BODY);

        JTextField title  = UITheme.textField();
        JTextArea  desc   = new JTextArea(5, 20);
        desc.setLineWrap(true); desc.setWrapStyleWord(true);
        desc.setFont(UITheme.BODY);
        JScrollPane descScroll = new JScrollPane(desc);
        descScroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));

        JTextField budget = UITheme.textField();

        int y = 0;
        gc.gridy = y++; form.add(label("Trade needed"),  gc);
        gc.gridy = y++; form.add(trade, gc);
        gc.gridy = y++; form.add(label("Short title"),   gc);
        gc.gridy = y++; form.add(title, gc);
        gc.gridy = y++; form.add(label("Describe the work"), gc);
        gc.gridy = y++; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        form.add(descScroll, gc);
        gc.fill = GridBagConstraints.HORIZONTAL; gc.weighty = 0;
        gc.gridy = y++; form.add(label("Budget (₹)"),    gc);
        gc.gridy = y++; form.add(budget, gc);

        JLabel msg = UITheme.muted(" ");
        msg.setForeground(UITheme.PRIMARY_DARK);
        gc.gridy = y++; form.add(msg, gc);

        JButton post = UITheme.accentButton("Post request");
        gc.gridy = y++; gc.insets = new Insets(14, 0, 4, 0);
        form.add(post, gc);

        post.addActionListener(e -> {
            if (title.getText().trim().isEmpty() || desc.getText().trim().isEmpty()) {
                msg.setForeground(UITheme.ACCENT);
                msg.setText("Please fill in the title and description.");
                return;
            }
            int b = 0;
            try { b = Integer.parseInt(budget.getText().trim()); } catch (Exception ignored) {}
            ServiceRequest r = DataStore.get().postRequest(
                    Session.current(), (Trade) trade.getSelectedItem(),
                    title.getText().trim(), desc.getText().trim(), b);
            msg.setForeground(UITheme.PRIMARY_DARK);
            msg.setText("Posted. Request id: " + r.id());
            title.setText(""); desc.setText(""); budget.setText("");
        });

        add(form, BorderLayout.CENTER);
    }

    /* --------------------------- technician: job board --------------------------- */

    private void buildTechnicianView() {
        com.villagetech.model.Technician me =
                (com.villagetech.model.Technician) Session.current();

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(UITheme.title("Job board"));
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(UITheme.muted("Open requests for " + me.trade().label() + "s near you."));
        add(titleGroup, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setOpaque(false);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBorder(new EmptyBorder(8, 0, 8, 0));

        List<ServiceRequest> jobs = DataStore.get().requestsFor(me.trade());
        if (jobs.isEmpty()) {
            JLabel empty = new JLabel("No open jobs for your trade right now. Check back soon.");
            empty.setFont(UITheme.BODY);
            empty.setForeground(UITheme.MUTED);
            list.add(empty);
        } else {
            for (ServiceRequest r : jobs) list.add(buildJobCard(r));
        }

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private JComponent buildJobCard(ServiceRequest r) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(10, 6));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 180));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER, 1, true),
                new EmptyBorder(14, 16, 14, 16)));

        JLabel title = new JLabel(r.trade().icon() + "  " + r.title());
        title.setFont(UITheme.H2);

        JLabel meta = new JLabel("by " + r.customerName() + "  ·  " + r.village() +
                "  ·  posted " + r.postedOn());
        meta.setFont(UITheme.SMALL);
        meta.setForeground(UITheme.MUTED);

        JLabel desc = new JLabel("<html><div style='width:640px;color:#495057'>" +
                r.description() + "</div></html>");
        desc.setFont(UITheme.BODY);

        JLabel budget = new JLabel("Budget ₹" + r.budgetRupees());
        budget.setFont(UITheme.H3);
        budget.setForeground(UITheme.ACCENT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(title,  BorderLayout.WEST);
        top.add(budget, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(meta);
        center.add(Box.createVerticalStrut(4));
        center.add(desc);

        JButton accept = UITheme.primaryButton("Accept job");
        accept.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "You have accepted \"" + r.title() + "\".\n"
                      + "Please call the customer to confirm timing.",
                        "Job accepted",
                        JOptionPane.INFORMATION_MESSAGE));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        actions.setOpaque(false);
        actions.add(accept);

        card.add(top,     BorderLayout.NORTH);
        card.add(center,  BorderLayout.CENTER);
        card.add(actions, BorderLayout.SOUTH);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 0, 10, 0));
        wrap.add(card);
        return wrap;
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.H3);
        return l;
    }
}
