package com.tysiac.agent;

import com.tysiac.engine.Card;
import com.tysiac.engine.GamePhase;
import com.tysiac.engine.ThousandRound;

import java.util.List;

// Kompletny przeciwnik: licytacja, musik, odkładanie i deklaracja wspólną heurystyką (tak jak w treningu), a
// rozgrywka kartami - wybraną strategią (losowa / heurystyczna / PPO).
public class GameAgent {

    private final AuctionHeuristic auction;
    private final CardPlayer cardPlayer;

    public GameAgent(AuctionHeuristic auction, CardPlayer cardPlayer) {
        this.auction = auction;
        this.cardPlayer = cardPlayer;
    }

    // Wykonuje jedną decyzję agenta w bieżącej fazie rozdania i zwraca jej opis.
    public AgentDecision act(ThousandRound round, int player) {
        GamePhase phase = round.getPhase();
        return switch (phase) {
            case BIDDING -> {
                int amount = auction.chooseBid(round, player);
                round.bid(player, amount);
                yield AgentDecision.bid(phase, amount);
            }
            case MUSIK_CHOICE -> {
                int index = auction.chooseMusik(round, player);
                round.chooseMusik(player, index);
                yield AgentDecision.musik(phase, index);
            }
            case DISCARDING -> {
                List<Card> cards = auction.chooseDiscard(round, player);
                round.discard(player, cards);
                yield AgentDecision.discard(phase, cards);
            }
            case DECLARING -> {
                int amount = auction.chooseDeclaration(round, player);
                round.declare(player, amount);
                yield AgentDecision.declare(phase, amount);
            }
            case PLAYING -> {
                Card card = cardPlayer.chooseCard(round, player);
                yield AgentDecision.play(phase, card, round.playCard(player, card));
            }
            case FINISHED -> throw new IllegalStateException("Rozdanie jest zakończone");
        };
    }

    public String getName() {
        return cardPlayer.name();
    }
}
