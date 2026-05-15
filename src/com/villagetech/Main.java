package com.villagetech;

import com.villagetech.ui.MainFrame;
import com.villagetech.util.UITheme;

import javax.swing.*;

/** Application entry point. */
public final class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background",   UITheme.BG);
        UIManager.put("OptionPane.background", UITheme.BG);
        UIManager.put("Label.foreground",   UITheme.TEXT);

        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
