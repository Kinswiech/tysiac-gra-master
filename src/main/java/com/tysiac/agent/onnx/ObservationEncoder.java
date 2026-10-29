package com.tysiac.agent.onnx;

import com.tysiac.engine.Card;
import com.tysiac.engine.CompletedTrick;
import com.tysiac.engine.Rank;
import com.tysiac.engine.Rules;
import com.tysiac.engine.Suit;
import com.tysiac.engine.ThousandRound;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

//Kodowanie stanu gry na wektor obserwacji modelu
public final class ObservationEncoder {

    public static final int SIZE_V1 = 24 * 5 + 5 + 4 * 3 + 8;
    public static final int SIZE_V2 = SIZE_V1 + 24 + 24 + 4 + 4 + 4;

    private static final double CONTRACT_NORMALIZATION = 300.0;
    private static final double ROUND_POINTS_NORMALIZATION = 250.0;
    private static final int CARDS = Card.DECK_SIZE;
    private static final int SUITS = Suit.values().length;

    private ObservationEncoder() {
    }

    //Długość wektora obserwacji dla wersji 1 albo 2
    public static int sizeOf(int version) {
        return switch (version) {
            case 1 -> SIZE_V1;
            case 2 -> SIZE_V2;
            default -> throw new IllegalArgumentException("Nieznana wersja obserwacji: " + version);
        };
    }

    //Rozpoznaje wersję obserwacji po rozmiarze wejścia modelu.
    public static int versionForSize(long size) {
        if (size == SIZE_V1) {
            return 1;
        }
        if (size == SIZE_V2) {
            return 2;
        }
        throw new IllegalArgumentException("Nieznany rozmiar obserwacji modelu: " + size);
    }

    public static float[] encode(ThousandRound round, int player, int version) {
        return encode(round, player, version, false);
    }

    public static float[] encode(ThousandRound round, int player, int version, boolean hiddenMusik) {
        return version == 2 ? encodeV2(round, player, hiddenMusik) : encodeV1(round, player, hiddenMusik);
    }

    //Wersja 1
    public static float[] encodeV1(ThousandRound round, int player) {
        return encodeV1(round, player, false);
    }

    static float[] encodeV1(ThousandRound round, int player, boolean hiddenMusik) {
        int opponent = 1 - player;
        float[] obs = new float[SIZE_V1];
        int handOffset = 0;
        int playedOffset = CARDS;
        int trickOffset = 2 * CARDS;
        int outOffset = 3 * CARDS;
        int oppKnownOffset = 4 * CARDS;

        round.getHand(player).forEach(c -> obs[handOffset + c.id()] = 1f);
        round.getPlayedCards().forEach(c -> obs[playedOffset + c.id()] = 1f);
        round.getCurrentTrick().forEach(pc -> obs[trickOffset + pc.card().id()] = 1f);
        if (!hiddenMusik) {
            round.getDeadCards().forEach(c -> obs[outOffset + c.id()] = 1f);
        }

        boolean isBidder = round.getBidder() != null && round.getBidder() == player;
        if (isBidder) {
            round.getDiscarded().forEach(c -> obs[outOffset + c.id()] = 1f);
        } else {
            // musik był odkryty - wiadomo, które karty wziął przeciwnik
            Set<Card> opponentHand = new HashSet<>(round.getHand(opponent));
            round.getTakenMusik().stream().filter(opponentHand::contains)
                    .forEach(c -> obs[oppKnownOffset + c.id()] = 1f);
        }

        int offset = 5 * CARDS;
        if (round.getTrump() == null) {
            obs[offset + 4] = 1f;
        } else {
            obs[offset + round.getTrump().ordinal()] = 1f;
        }
        offset += 5;

        for (Suit suit : Rules.meldsInHand(round.getHand(player))) {
            obs[offset + suit.ordinal()] = 1f;
        }
        offset += SUITS;

        for (ThousandRound.Meld meld : round.getMelds()) {
            int base = meld.player() == player ? offset : offset + SUITS;
            obs[base + meld.suit().ordinal()] = 1f;
        }
        offset += 2 * SUITS;

        boolean isLeading = round.getCurrentTrick().isEmpty();
        boolean canMeldNow = isLeading && round.getTrickNumber() > 1;
        int bidderPoints = round.getBidder() == null ? 0 : round.roundPoints(round.getBidder());
        int missing = Math.max(0, round.getContract() - bidderPoints);

        obs[offset++] = isLeading ? 1f : 0f;
        obs[offset++] = canMeldNow ? 1f : 0f;
        obs[offset++] = isBidder ? 1f : 0f;
        obs[offset++] = (float) (round.getContract() / CONTRACT_NORMALIZATION);
        obs[offset++] = (float) Math.min(1.0, round.roundPoints(player) / ROUND_POINTS_NORMALIZATION);
        obs[offset++] = (float) Math.min(1.0, round.roundPoints(opponent) / ROUND_POINTS_NORMALIZATION);
        obs[offset++] = (float) Math.min(1.0, missing / CONTRACT_NORMALIZATION);
        obs[offset] = (float) (round.getHand(player).size() / 10.0);
        return obs;
    }

    //Wersja 2
    public static float[] encodeV2(ThousandRound round, int player) {
        return encodeV2(round, player, false);
    }

    static float[] encodeV2(ThousandRound round, int player, boolean hiddenMusik) {
        int opponent = 1 - player;
        float[] obs = new float[SIZE_V2];
        System.arraycopy(encodeV1(round, player, hiddenMusik), 0, obs, 0, SIZE_V1);

        int offset = SIZE_V1;
        for (CompletedTrick trick : round.getTrickHistory()) {
            if (trick.leadPlayer() == opponent) {
                obs[offset + trick.leadCard().id()] = 1f;
            }
            if (trick.responsePlayer() == opponent) {
                obs[offset + trick.responseCard().id()] = 1f;
            }
        }
        offset += CARDS;

        List<Card> unseen = round.unseenCards(player);
        for (Card card : round.getHand(player)) {
            boolean boss = unseen.stream().noneMatch(u -> u.suit() == card.suit() && u.strength() > card.strength());
            if (boss) {
                obs[offset + card.id()] = 1f;
            }
        }
        offset += CARDS;

        for (Suit suit : round.getVoidSuits(opponent)) {
            obs[offset + suit.ordinal()] = 1f;
        }
        offset += SUITS;

        for (Card card : unseen) {
            obs[offset + card.suit().ordinal()] += (float) (1.0 / 6.0);
        }
        offset += SUITS;

        Set<Card> opponentPossible = new HashSet<>(unseen);
        if (round.getBidder() != null && round.getBidder() == opponent) {
            Set<Card> opponentHand = new HashSet<>(round.getHand(opponent));
            round.getTakenMusik().stream().filter(opponentHand::contains).forEach(opponentPossible::add);
        }
        Set<Suit> melded = new HashSet<>();
        round.getMelds().forEach(m -> melded.add(m.suit()));
        for (Suit suit : Suit.values()) {
            if (!melded.contains(suit)
                    && opponentPossible.contains(Card.of(Rank.KING, suit))
                    && opponentPossible.contains(Card.of(Rank.QUEEN, suit))) {
                obs[offset + suit.ordinal()] = 1f;
            }
        }
        return obs;
    }

    //Maska legalnych akcji
    public static boolean[] actionMask(ThousandRound round, int player, boolean forceMeld) {
        boolean[] mask = new boolean[CARDS];
        if (round.isDone()) {
            return mask;
        }
        List<Card> legal = round.legalMoves(player);
        if (forceMeld && round.getCurrentTrick().isEmpty()) {
            List<Card> meldCards = legal.stream().filter(c -> round.canMeld(player, c)).toList();
            if (!meldCards.isEmpty()) {
                legal = meldCards;
            }
        }
        legal.forEach(c -> mask[c.id()] = true);
        return mask;
    }
}
