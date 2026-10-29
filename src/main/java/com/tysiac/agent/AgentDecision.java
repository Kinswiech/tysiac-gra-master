package com.tysiac.agent;

import com.tysiac.engine.Card;
import com.tysiac.engine.GamePhase;
import com.tysiac.engine.PlayResult;

import java.util.List;

//Opis decyzji agenta trafia do historii ruchów
public record AgentDecision(GamePhase phase, Integer amount, Integer musikIndex, List<Card> cards,
                            PlayResult playResult) {

    static AgentDecision bid(GamePhase phase, int amount) {
        return new AgentDecision(phase, amount, null, List.of(), null);
    }

    static AgentDecision musik(GamePhase phase, int index) {
        return new AgentDecision(phase, null, index, List.of(), null);
    }

    static AgentDecision discard(GamePhase phase, List<Card> cards) {
        return new AgentDecision(phase, null, null, List.copyOf(cards), null);
    }

    static AgentDecision declare(GamePhase phase, int amount) {
        return new AgentDecision(phase, amount, null, List.of(), null);
    }

    static AgentDecision play(GamePhase phase, Card card, PlayResult result) {
        return new AgentDecision(phase, null, null, List.of(card), result);
    }
}
