package com.tysiac.engine;

import java.util.List;
import java.util.stream.IntStream;

//Karta do gry. Niemutowalna, porównywana po wartości
public record Card(Rank rank, Suit suit) {

    public static final int DECK_SIZE = 24;

    public static final List<Card> ALL = IntStream.range(0, DECK_SIZE).mapToObj(Card::fromId).toList();

    public Card {
        if (rank == null || suit == null) {
            throw new IllegalArgumentException("Karta musi mieć figurę i kolor");
        }
    }

    //Karta z figury i koloru
    public static Card of(Rank rank, Suit suit) {
        return new Card(rank, suit);
    }

    //Karta z numeru 0-23
    public static Card fromId(int id) {
        if (id < 0 || id >= DECK_SIZE) {
            throw new IllegalArgumentException("Nieprawidłowe id karty: " + id);
        }
        int ranks = Rank.values().length;
        return new Card(Rank.values()[id % ranks], Suit.values()[id / ranks]);
    }

    //Numer karty 0-23: kolor * 6 + figura
    public int id() {
        return suit.ordinal() * Rank.values().length + rank.ordinal();
    }

    public int points() {
        return rank.getPoints();
    }

    public int strength() {
        return rank.getStrength();
    }

    public boolean isMeldRank() {
        return rank == Rank.KING || rank == Rank.QUEEN;
    }

    @Override
    public String toString() {
        return rank.getLabel() + suit.getSymbol();
    }
}
