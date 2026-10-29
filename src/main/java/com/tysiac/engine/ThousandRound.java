package com.tysiac.engine;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.IntStream;

//Jedno rozdanie Tysiąca dla dwóch graczy
public class ThousandRound {

    private static final Comparator<Card> BY_ID = Comparator.comparingInt(Card::id);

    //karty: ręce graczy, ręce startowe i dwa musiki
    private final int dealer;
    private final List<List<Card>> hands = List.of(new ArrayList<>(), new ArrayList<>());
    private final List<List<Card>> initialHands;
    private final List<List<Card>> musiki;

    //gdzie jesteśmy: faza rozdania i czyj ruch
    private GamePhase phase = GamePhase.BIDDING;
    private int currentPlayer;

    //licytacja, musik, odłożone karty i kontrakt
    private final List<BidEntry> bidHistory = new ArrayList<>();
    private int bid;
    private Integer bidder;
    private int contract;
    private Integer chosenMusik;
    private final List<Card> takenMusik = new ArrayList<>();
    private final List<Card> deadCards = new ArrayList<>();
    private final List<Card> discarded = new ArrayList<>();

    //rozgrywka: punkty z kart i meldunków, atut, bieżąca lewa, historia lew,
    //kolory, których gracz na pewno nie ma
    private final int[] cardPoints = new int[Rules.PLAYERS];
    private final int[] meldPoints = new int[Rules.PLAYERS];
    private final int[] tricksWon = new int[Rules.PLAYERS];
    private final List<Meld> melds = new ArrayList<>();
    private Suit trump;
    private final List<PlayedCard> currentTrick = new ArrayList<>();
    private final List<Card> playedCards = new ArrayList<>();
    private final List<CompletedTrick> trickHistory = new ArrayList<>();
    private final List<Set<Suit>> voidSuits = List.of(EnumSet.noneOf(Suit.class), EnumSet.noneOf(Suit.class));
    private int trickNumber = 1;

    //Karta zagrana do bieżącej lewy
    public record PlayedCard(int player, Card card) {
    }

    //Zgłoszony meldunek
    public record Meld(int player, Suit suit) {
    }

    //Tworzy rozdanie z potasowanej talii: karty 0-9 dla gracza 0, 10-19 dla gracza 1, 20-21 musik nr 0, 22-23 musik nr 1
    public ThousandRound(List<Card> shuffledDeck, int dealer) {
        if (shuffledDeck.size() != Card.DECK_SIZE || new HashSet<>(shuffledDeck).size() != Card.DECK_SIZE) {
            throw new IllegalArgumentException("Talia musi zawierać 24 różne karty");
        }
        if (dealer != 0 && dealer != 1) {
            throw new IllegalArgumentException("Rozdający musi być graczem 0 albo 1");
        }
        this.dealer = dealer;
        hands.get(0).addAll(shuffledDeck.subList(0, Rules.HAND_SIZE));
        hands.get(1).addAll(shuffledDeck.subList(Rules.HAND_SIZE, 2 * Rules.HAND_SIZE));
        hands.forEach(hand -> hand.sort(BY_ID));
        this.initialHands = List.of(List.copyOf(hands.get(0)), List.copyOf(hands.get(1)));
        this.musiki = List.of(List.copyOf(shuffledDeck.subList(20, 22)), List.copyOf(shuffledDeck.subList(22, 24)));
        this.currentPlayer = 1 - dealer;
    }

    //Nowe rozdanie z losowo potasowaną talią
    public static ThousandRound deal(Random random, int dealer) {
        Deck deck = new Deck();
        deck.shuffle(random);
        return new ThousandRound(new ArrayList<>(deck.cards()), dealer);
    }

    //Rozdanie z jawnie podanymi kartami
    public static ThousandRound fromHands(List<Card> hand0, List<Card> hand1, List<Card> musik0,
                                          List<Card> musik1, int dealer) {
        List<Card> deck = new ArrayList<>();
        deck.addAll(hand0);
        deck.addAll(hand1);
        deck.addAll(musik0);
        deck.addAll(musik1);
        return new ThousandRound(deck, dealer);
    }

    //Licytacja

    //Dozwolone odzywki lub pas
    public List<Integer> legalBids(int player) {
        if (phase != GamePhase.BIDDING || player != currentPlayer) {
            return List.of();
        }
        if (bidHistory.isEmpty()) {
            return List.of(Rules.MIN_BID);
        }
        int limit = Rules.bidLimit(hands.get(player));
        List<Integer> options = new ArrayList<>();
        options.add(Rules.PASS);
        for (int amount = bid + Rules.BID_STEP; amount <= limit; amount += Rules.BID_STEP) {
            options.add(amount);
        }
        return options;
    }

    //Odzywka w licytacji
    public void bid(int player, int amount) {
        requirePhase(GamePhase.BIDDING);
        requireTurn(player);
        if (!legalBids(player).contains(amount)) {
            throw new GameRuleException("Nielegalna licytacja: " + amount);
        }
        bidHistory.add(new BidEntry(player, amount));
        if (amount == Rules.PASS) {
            bidder = 1 - player;
            currentPlayer = bidder;
            phase = GamePhase.MUSIK_CHOICE;
        } else {
            bid = amount;
            bidder = player;
            currentPlayer = 1 - player;
        }
    }

    //Musik, odkładanie, deklaracja

    //Zwycięzca licytacji bierze jeden z dwóch musików (2 karty) do ręki, drugi wypada z gry
    public void chooseMusik(int player, int musikIndex) {
        requirePhase(GamePhase.MUSIK_CHOICE);
        requireTurn(player);
        if (musikIndex != 0 && musikIndex != 1) {
            throw new GameRuleException("Musik ma numer 0 albo 1");
        }
        chosenMusik = musikIndex;
        takenMusik.addAll(musiki.get(musikIndex));
        deadCards.addAll(musiki.get(1 - musikIndex));
        List<Card> hand = hands.get(player);
        hand.addAll(takenMusik);
        hand.sort(BY_ID);
        phase = GamePhase.DISCARDING;
    }

    //Rozgrywający odkłada 2 karty
    public void discard(int player, List<Card> cards) {
        requirePhase(GamePhase.DISCARDING);
        requireTurn(player);
        if (cards.size() != Rules.MUSIK_SIZE || new HashSet<>(cards).size() != Rules.MUSIK_SIZE) {
            throw new GameRuleException("Trzeba odłożyć dokładnie 2 różne karty");
        }
        List<Card> hand = hands.get(player);
        if (!hand.containsAll(cards)) {
            throw new GameRuleException("Możesz odłożyć tylko karty z ręki");
        }
        hand.removeAll(cards);
        discarded.addAll(cards);
        phase = GamePhase.DECLARING;
    }

    //Dozwolone deklaracje: od wylicytowanej stawki do limitu ręki po wzięciu musiku
    public List<Integer> legalDeclarations() {
        if (bidder == null) {
            return List.of();
        }
        int limit = Math.max(Rules.bidLimit(hands.get(bidder)), bid);
        return IntStream.iterate(bid, amount -> amount <= limit, amount -> amount + Rules.BID_STEP)
                .boxed().toList();
    }

    //ile rozgrywający zagra - co najmniej wygrana licytacja, co 10. Po niej zaczyna się rozgrywka, wychodzi rozgrywający
    public void declare(int player, int amount) {
        requirePhase(GamePhase.DECLARING);
        requireTurn(player);
        if (!legalDeclarations().contains(amount)) {
            throw new GameRuleException("Nielegalna deklaracja: " + amount);
        }
        contract = amount;
        currentPlayer = bidder;
        phase = GamePhase.PLAYING;
    }

    //Rozgrywka

    //Legalne karty, dowolna przy wyjściu, potem obowiązek koloru, a przy jego braku - atutu
    public List<Card> legalMoves(int player) {
        if (phase != GamePhase.PLAYING || player != currentPlayer) {
            return List.of();
        }
        List<Card> hand = hands.get(player);
        if (currentTrick.isEmpty()) {
            return List.copyOf(hand);
        }
        Suit leadSuit = currentTrick.getFirst().card().suit();
        List<Card> inLeadSuit = hand.stream().filter(c -> c.suit() == leadSuit).toList();
        if (!inLeadSuit.isEmpty()) {
            return inLeadSuit;
        }
        if (trump != null) {
            List<Card> trumps = hand.stream().filter(c -> c.suit() == trump).toList();
            if (!trumps.isEmpty()) {
                return trumps;
            }
        }
        return List.copyOf(hand);
    }

    //Czy zagranie tej karty jest meldunkiem
    public boolean canMeld(int player, Card card) {
        if (!currentTrick.isEmpty() || trickNumber == 1 || !card.isMeldRank()) {
            return false;
        }
        Rank partner = card.rank() == Rank.KING ? Rank.QUEEN : Rank.KING;
        return hands.get(player).contains(Card.of(partner, card.suit()));
    }

    //Czy karta dołożona bije kartę wyjściową
    public boolean beats(Card leadCard, Card card) {
        if (card.suit() == leadCard.suit()) {
            return card.strength() > leadCard.strength();
        }
        return trump != null && card.suit() == trump;
    }

    //Zagranie karty z kontrolą zasad: trzeba dołożyć do koloru, a bez niego przebić atutem
    public PlayResult playCard(int player, Card card) {
        requirePhase(GamePhase.PLAYING);
        requireTurn(player);
        if (!legalMoves(player).contains(card)) {
            throw new GameRuleException("Nielegalny ruch: " + card);
        }

        Suit meld = null;
        int meldValue = 0;
        if (canMeld(player, card)) {
            meld = card.suit();
            meldValue = meld.getMeldPoints();
            meldPoints[player] += meldValue;
            trump = meld;
            melds.add(new Meld(player, meld));
        }

        //wnioskowanie o brakach w kolorze
        if (!currentTrick.isEmpty()) {
            Card leadCard = currentTrick.getFirst().card();
            if (card.suit() != leadCard.suit()) {
                voidSuits.get(player).add(leadCard.suit());
                if (trump != null && card.suit() != trump) {
                    voidSuits.get(player).add(trump);
                }
            }
        }

        hands.get(player).remove(card);
        currentTrick.add(new PlayedCard(player, card));

        CompletedTrick completed = null;
        if (currentTrick.size() == Rules.PLAYERS) {
            completed = resolveTrick();
        } else {
            currentPlayer = 1 - player;
        }
        return new PlayResult(player, card, meld, meldValue, completed);
    }

    //Rozstrzyga lewę po drugiej karcie, zwycięzca bierze punkty obu kart i wychodzi do następnej lewy
    private CompletedTrick resolveTrick() {
        PlayedCard lead = currentTrick.get(0);
        PlayedCard response = currentTrick.get(1);
        int winner = beats(lead.card(), response.card()) ? response.player() : lead.player();
        int points = lead.card().points() + response.card().points();

        CompletedTrick trick = new CompletedTrick(lead.player(), lead.card(), response.player(), response.card(),
                trump, winner, points);
        playedCards.add(lead.card());
        playedCards.add(response.card());
        trickHistory.add(trick);
        cardPoints[winner] += points;
        tricksWon[winner]++;
        currentTrick.clear();
        currentPlayer = winner;
        trickNumber++;

        if (hands.get(0).isEmpty() && hands.get(1).isEmpty()) {
            phase = GamePhase.FINISHED;
        }
        return trick;
    }

    //Wynik rozdania

    //Punkty w rozdaniu karty + meldunki
    public int roundPoints(int player) {
        return cardPoints[player] + meldPoints[player];
    }

    public boolean isDone() {
        return phase == GamePhase.FINISHED;
    }

    //Czy rozgrywający ugrał deklarację
    public boolean contractMade() {
        requireBidder();
        return roundPoints(bidder) >= contract;
    }

    //Zmiana wyniku partii po rozdaniu: rozgrywający +/- kontrakt, obrońca swoje punkty zaokrąglone do dziesiątek
    //chyba, że jest na beczce
    public int[] scoreDeltas(int[] matchScores, boolean barrel) {
        requireBidder();
        int[] deltas = new int[Rules.PLAYERS];
        int defender = 1 - bidder;
        deltas[bidder] = contractMade() ? contract : -contract;
        int defenderPoints = Rules.roundToTen(roundPoints(defender));
        if (barrel && matchScores != null && matchScores[defender] >= Rules.BARREL_SCORE) {
            defenderPoints = 0;
        }
        deltas[defender] = defenderPoints;
        return deltas;
    }

    public int[] scoreDeltas() {
        return scoreDeltas(null, true);
    }

    //Pomocnicze

    //Karty, których gracz jeszcze nie widział
    public List<Card> unseenCards(int player) {
        Set<Card> known = new HashSet<>(hands.get(player));
        known.addAll(playedCards);
        known.addAll(deadCards);
        currentTrick.forEach(pc -> known.add(pc.card()));
        if (bidder != null && bidder == player) {
            known.addAll(discarded);
        }
        return Card.ALL.stream().filter(c -> !known.contains(c)).toList();
    }

    // Akcja tylko w podanej fazie, inaczej GameRuleException
    private void requirePhase(GamePhase expected) {
        if (phase != expected) {
            throw new GameRuleException("Niewłaściwa faza gry: " + phase + " (oczekiwano " + expected + ")");
        }
    }

    //Akcja tylko dla gracza, który ma ruch
    private void requireTurn(int player) {
        if (player != currentPlayer) {
            throw new GameRuleException("Teraz ruch gracza " + currentPlayer);
        }
    }

    //Wynik rozdania ma sens dopiero, gdy jest rozgrywający
    private void requireBidder() {
        if (bidder == null || phase != GamePhase.FINISHED && phase != GamePhase.PLAYING) {
            throw new GameRuleException("Rozdanie nie ma jeszcze kontraktu");
        }
    }

    //Gettery

    public int getDealer() {
        return dealer;
    }

    public GamePhase getPhase() {
        return phase;
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public List<Card> getHand(int player) {
        return Collections.unmodifiableList(hands.get(player));
    }

    public List<Card> getInitialHand(int player) {
        return initialHands.get(player);
    }

    public List<List<Card>> getMusiki() {
        return musiki;
    }

    public List<BidEntry> getBidHistory() {
        return Collections.unmodifiableList(bidHistory);
    }

    public int getBid() {
        return bid;
    }

    public Integer getBidder() {
        return bidder;
    }

    public int getContract() {
        return contract;
    }

    public Integer getChosenMusik() {
        return chosenMusik;
    }

    public List<Card> getTakenMusik() {
        return Collections.unmodifiableList(takenMusik);
    }

    public List<Card> getDeadCards() {
        return Collections.unmodifiableList(deadCards);
    }

    public List<Card> getDiscarded() {
        return Collections.unmodifiableList(discarded);
    }

    public int getCardPoints(int player) {
        return cardPoints[player];
    }

    public int getMeldPoints(int player) {
        return meldPoints[player];
    }

    public int getTricksWon(int player) {
        return tricksWon[player];
    }

    public List<Meld> getMelds() {
        return Collections.unmodifiableList(melds);
    }

    public Suit getTrump() {
        return trump;
    }

    public List<PlayedCard> getCurrentTrick() {
        return Collections.unmodifiableList(currentTrick);
    }

    public List<Card> getPlayedCards() {
        return Collections.unmodifiableList(playedCards);
    }

    public List<CompletedTrick> getTrickHistory() {
        return Collections.unmodifiableList(trickHistory);
    }

    public Set<Suit> getVoidSuits(int player) {
        return Collections.unmodifiableSet(voidSuits.get(player));
    }

    public int getTrickNumber() {
        return trickNumber;
    }
}
