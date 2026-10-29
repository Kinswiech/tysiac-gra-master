package com.tysiac.model.move;

import com.tysiac.engine.Card;
import com.tysiac.model.match.Seat;

import java.util.List;
import java.util.stream.Collectors;

//Ruch zapamiętany w trakcie rozdania; zapisywany do bazy po rozliczeniu rozdania
public record MoveRecord(Seat actor, MoveType type, Integer amount, List<Card> cards) {

    //Zamienia ruch na encję do zapisu w bazie
    public GameMove toEntity(int seq) {
        GameMove move = new GameMove();
        move.setSeq(seq);
        move.setActor(actor);
        move.setMoveType(type);
        move.setAmount(amount);
        move.setCards(cards.isEmpty() ? null
                : cards.stream().map(c -> String.valueOf(c.id())).collect(Collectors.joining(",")));
        return move;
    }
}
