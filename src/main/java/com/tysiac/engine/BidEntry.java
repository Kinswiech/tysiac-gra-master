package com.tysiac.engine;

//Pojedyncza decyzja w licytacji
public record BidEntry(int player, int amount) {

    public boolean isPass() {
        return amount == Rules.PASS;
    }
}
