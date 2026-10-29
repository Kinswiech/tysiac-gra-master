package com.tysiac.engine;

//Kolory kart. Kolejność jest taka sama jak lista SUITS, od niej zależy id karty, a więc i kodowanie obserwacji modelu RL
public enum Suit {
    CLUBS("♣", 60),
    DIAMONDS("♦", 80),
    HEARTS("♥", 100),
    SPADES("♠", 40);

    private final String symbol;
    private final int meldPoints;

    Suit(String symbol, int meldPoints) {
        this.symbol = symbol;
        this.meldPoints = meldPoints;
    }

    public String getSymbol() {
        return symbol;
    }

    public int getMeldPoints() {
        return meldPoints;
    }

    public boolean isRed() {
        return this == HEARTS || this == DIAMONDS;
    }
}
