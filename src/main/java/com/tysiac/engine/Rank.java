package com.tysiac.engine;

//Figury kart od najsłabszej do najsilniejszej
public enum Rank {
    NINE("9", 0),
    JACK("J", 2),
    QUEEN("Q", 3),
    KING("K", 4),
    TEN("10", 10),
    ACE("A", 11);

    private final String label;
    private final int points;

    Rank(String label, int points) {
        this.label = label;
        this.points = points;
    }

    public String getLabel() {
        return label;
    }

    public int getPoints() {
        return points;
    }

    public int getStrength() {
        return ordinal();
    }
}
