package com.villagetech.model;

/** Core rural-economy trades supported by the platform. */
public enum Trade {
    PLUMBER("Plumber", "\uD83D\uDEBF"),
    ELECTRICIAN("Electrician", "\u26A1"),
    CARPENTER("Carpenter", "\uD83D\uDD28"),
    MASON("Mason", "\uD83E\uDDF1"),
    MECHANIC("Mechanic", "\uD83D\uDD27"),
    WELDER("Welder", "\uD83D\uDD25"),
    FARMER("Farmer", "\uD83C\uDF3E"),
    TAILOR("Tailor", "\uD83E\uDDF5"),
    PAINTER("Painter", "\uD83C\uDFA8"),
    BOREWELL("Borewell Tech", "\uD83D\uDCA7");

    private final String label;
    private final String icon;

    Trade(String label, String icon) {
        this.label = label;
        this.icon  = icon;
    }

    public String label() { return label; }
    public String icon()  { return icon;  }

    @Override public String toString() { return icon + "  " + label; }
}
