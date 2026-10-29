package com.tysiac.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

//Talia 24 kart do Tysiąca, 9, J, Q, K, 10, A w czterech kolorach
public class Deck {

    private final List<Card> cards = new ArrayList<>(Card.ALL);

    //Tasuje talię podanym generatorem
    public void shuffle(Random random) {
        Collections.shuffle(cards, random);
    }

    //Rozdaj jedną kartę z góry talii
    public Card dealCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Talia jest pusta!");
        }
        return cards.removeLast();
    }

    //Karty w aktualnej kolejności
    public List<Card> cards() {
        return Collections.unmodifiableList(cards);
    }

    public int size() {
        return cards.size();
    }
}
