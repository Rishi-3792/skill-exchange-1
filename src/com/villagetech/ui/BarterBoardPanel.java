package com.villagetech.ui;

import com.villagetech.model.BarterOffer;
import com.villagetech.model.Trade;
import com.villagetech.service.DataStore;
import com.villagetech.service.Session;
import com.villagetech.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** The skill-for-skill barter board — browse offers and post your own. */
public class BarterBoardPanel extends JPanel {

    private final JPanel list = new JPanel();

    public BarterBoardPanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(UITheme.title("Skill barter"));
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(UITheme.muted("Trade your skill for another. No cash required."));

        JButton newOffer = UITheme.accentButton("+  New barter offer");
        newOffer.addActionListener(e -> openNewOfferDialog());

        header.add(titleGroup, BorderLayout.WEST);
        header.add(newOffer,   BorderLayout.EAST);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setOpaque(false);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void refresh() {
        list.removeAll();
        for (BarterOffer o : DataStore.get().allBarters()) list.add(buildCard(o));
        if (DataStore.get().allBarters().isEmpty()) {
            JLabel empty = new JLabel("No barter offers yet. Be the first to post one.");
            empty.setFont(UITheme.BODY);
            empty.setForeground(UITheme.MUTED);
            list.add(empty);
        }
        list.revalidate();
        list.repaint();
    }

    private JComponent buildCard(BarterOffer o) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(10, 6));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 170));

        JLabel exchange = new JLabel(
                o.offering().icon() + " " + o.offering().label()
                        + "   \u21C4   "
                        + o.wanting().icon() + " " + o.wanting().label());
        exchange.setFont(UITheme.H2);
        exchange.setForeground(UITheme.PRIMARY_DARK);

        JLabel by = new JLabel("posted by " + o.posterName() + "  ·  " + o.village()
                + "  ·  " + o.postedOn());
        by.setFont(UITheme.SMALL);
        by.setForeground(UITheme.MUTED);

        JLabel details = new JLabel("<html><div style='width:640px;color:#495057'>"
                + o.details() + "</div></html>");
        details.setFont(UITheme.BODY);

        JButton accept = UITheme.primaryButton(o.matched() ? "Matched" : "I can help");
        accept.setEnabled(!o.matched() &&
                !o.posterId().equals(Session.current().id()));
        accept.addActionListener(e -> {
            o.markMatched();
            JOptionPane.showMessageDialog(this,
                    "Great. " + o.posterName() + " will be notified.\n"
                  + "Please coordinate the exchange directly.",
                    "Barter matched",
                    JOptionPane.INFORMATION_MESSAGE);
            refresh();
        });

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(exchange, BorderLayout.WEST);
        top.add(accept,   BorderLayout.EAST);

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.add(by);
        body.add(Box.createVerticalStrut(4));
        body.add(details);

        card.add(top,  BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(0, 0, 10, 0));
        wrap.add(card);
        return wrap;
    }

    private void openNewOfferDialog() {
        JComboBox<Trade> offering = new JComboBox<>(Trade.values());
        JComboBox<Trade> wanting  = new JComboBox<>(Trade.values());
        JTextArea details = new JTextArea(5, 30);
        details.setLineWrap(true); details.setWrapStyleWord(true);
        details.setFont(UITheme.BODY);
        JScrollPane scroll = new JScrollPane(details);

        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UITheme.BG);
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 6, 6, 6);
        gc.gridx = 0; gc.weightx = 1;
        int y = 0;
        gc.gridy = y++; p.add(label("I can offer"), gc);
        gc.gridy = y++; p.add(offering, gc);
        gc.gridy = y++; p.add(label("I am looking for"), gc);
        gc.gridy = y++; p.add(wanting, gc);
        gc.gridy = y++; p.add(label("Details"), gc);
        gc.gridy = y++; gc.fill = GridBagConstraints.BOTH; gc.weighty = 1;
        p.add(scroll, gc);

        int res = JOptionPane.showConfirmDialog(this, p,
                "New barter offer", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            if (offering.getSelectedItem() == wanting.getSelectedItem()) {
                JOptionPane.showMessageDialog(this,
                        "Offering and wanted trades cannot be the same.");
                return;
            }
            DataStore.get().postBarter(Session.current(),
                    (Trade) offering.getSelectedItem(),
                    (Trade) wanting.getSelectedItem(),
                    details.getText().trim());
            refresh();
        }
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UITheme.H3);
        return l;
    }
}
