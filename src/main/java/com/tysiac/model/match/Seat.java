package com.tysiac.model.match;

//Miejsce przy stole. Indeks = numer gracza w silniku gry
public enum Seat {
    AGENT(0),
    HUMAN(1);

    private final int index;

    Seat(int index) {
        this.index = index;
    }

    public int index() {
        return index;
    }

    // Drugi gracz przy stole.
    public Seat opponent() {
        return this == AGENT ? HUMAN : AGENT;
    }

    // Miejsce z numeru gracza w silniku.
    public static Seat of(int index) {
        return index == AGENT.index ? AGENT : HUMAN;
    }
}
