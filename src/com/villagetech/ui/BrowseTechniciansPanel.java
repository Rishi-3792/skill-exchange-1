package com.villagetech.ui;

import com.villagetech.model.Technician;
import com.villagetech.model.Trade;
import com.villagetech.service.DataStore;
import com.villagetech.util.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/** Lists technicians as cards, filterable by trade. */
public class BrowseTechniciansPanel extends JPanel {

    private final JPanel grid = new JPanel();
    private final JComboBox<Object> tradeFilter;

    public BrowseTechniciansPanel() {
        setLayout(new BorderLayout(0, 14));
        setOpaque(false);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setOpaque(false);
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.add(UITheme.title("Find a technician"));
        titleGroup.add(Box.createVerticalStrut(4));
        titleGroup.add(UITheme.muted("Verified skilled workers from your area and nearby villages."));

        Object[] options = new Object[Trade.values().length + 1];
        options[0] = "All trades";
        System.arraycopy(Trade.values(), 0, options, 1, Trade.values().length);
        tradeFilter = new JComboBox<>(options);
        tradeFilter.setFont(UITheme.BODY);
        tradeFilter.setPreferredSize(new Dimension(200, 34));
        tradeFilter.addActionListener(e -> refresh());

        JPanel filterBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBox.setOpaque(false);
        filterBox.add(UITheme.muted("Filter by trade: "));
        filterBox.add(tradeFilter);

        header.add(titleGroup,  BorderLayout.WEST);
        header.add(filterBox,   BorderLayout.EAST);

        grid.setLayout(new GridLayout(0, 2, 14, 14));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(8, 0, 8, 0));

        JScrollPane scroll = new JScrollPane(grid);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        refresh();
    }

    private void refresh() {
        grid.removeAll();
        Object sel = tradeFilter.getSelectedItem();
        Trade  t   = (sel instanceof Trade) ? (Trade) sel : null;
        List<Technician> list = DataStore.get().techniciansByTrade(t);
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No technicians found for this trade yet.");
            empty.setFont(UITheme.BODY);
            empty.setForeground(UITheme.MUTED);
            grid.setLayout(new FlowLayout(FlowLayout.LEFT));
            grid.add(empty);
        } else {
            grid.setLayout(new GridLayout(0, 2, 14, 14));
            for (Technician tech : list) grid.add(buildCard(tech));
        }
        grid.revalidate();
        grid.repaint();
    }

    private JComponent buildCard(Technician t) {
        JPanel card = UITheme.card();
        card.setLayout(new BorderLayout(10, 10));

        JLabel avatar = new JLabel(t.trade().icon(), SwingConstants.CENTER);
        avatar.setFont(new Font("SansSerif", Font.PLAIN, 36));
        avatar.setPreferredSize(new Dimension(64, 64));
        avatar.setOpaque(true);
        avatar.setBackground(new Color(245, 240, 225));
        avatar.setBorder(BorderFactory.createLineBorder(UITheme.BORDER, 1, true));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(t.name());
        name.setFont(UITheme.H2);
        name.setForeground(UITheme.TEXT);

        JLabel trade = new JLabel(t.trade().label() + "  ·  " + t.village());
        trade.setFont(UITheme.BODY);
        trade.setForeground(UITheme.PRIMARY_DARK);

        JLabel stats = new JLabel(String.format(
                "\u2605 %.1f   ·   %d jobs   ·   %d yrs exp",
                t.rating(), t.jobsDone(), t.yearsExperience()));
        stats.setFont(UITheme.SMALL);
        stats.setForeground(UITheme.MUTED);

        JLabel bio = new JLabel("<html><div style='width:260px;color:#495057'>" +
                t.bio() + "</div></html>");
        bio.setFont(UITheme.BODY);
        bio.setBorder(new EmptyBorder(6, 0, 6, 0));

        info.add(name);
        info.add(Box.createVerticalStrut(2));
        info.add(trade);
        info.add(Box.createVerticalStrut(4));
        info.add(stats);
        info.add(bio);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));

        JLabel rate = new JLabel("₹" + t.dayRateRupees());
        rate.setFont(new Font("SansSerif", Font.BOLD, 20));
        rate.setForeground(UITheme.ACCENT);
        rate.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JLabel perDay = new JLabel("per day");
        perDay.setFont(UITheme.SMALL);
        perDay.setForeground(UITheme.MUTED);
        perDay.setAlignmentX(Component.RIGHT_ALIGNMENT);

        JButton book = UITheme.primaryButton("Contact");
        book.setAlignmentX(Component.RIGHT_ALIGNMENT);
        book.addActionListener(e ->
                JOptionPane.showMessageDialog(this,
                        "Call " + t.name() + " at " + t.phone(),
                        "Contact technician",
                        JOptionPane.INFORMATION_MESSAGE));

        right.add(rate);
        right.add(perDay);
        right.add(Box.createVerticalStrut(10));
        right.add(book);
        right.add(Box.createVerticalGlue());

        card.add(avatar, BorderLayout.WEST);
        card.add(info,   BorderLayout.CENTER);
        card.add(right,  BorderLayout.EAST);
        return card;
    }
}
