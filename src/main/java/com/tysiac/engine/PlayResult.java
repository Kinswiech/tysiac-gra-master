package com.tysiac.engine;

//Skutek zagrania karty
public record PlayResult(int player, Card card, Suit meld, int meldPoints, CompletedTrick completedTrick) {

    //Czy tym zagraniem zakończyła się lewa
    public boolean trickFinished() {
        return completedTrick != null;
    }
}
