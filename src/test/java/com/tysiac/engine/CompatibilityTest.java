package com.tysiac.engine;

import com.tysiac.agent.AuctionHeuristic;
import com.tysiac.agent.HeuristicCardPlayer;
import com.tysiac.agent.onnx.ObservationEncoder;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Test zgodności silników Python <-> Java.
class CompatibilityTest {

    private static final float OBS_TOLERANCE = 1e-5f;

    @TestFactory
    @DisplayName("Silnik Javy odtwarza rozdania z silnika Pythona")
    Stream<DynamicTest> replayPythonRounds() throws IOException {
        List<RoundFixture> fixtures = loadFixtures();
        return fixtures.stream().map(f -> DynamicTest.dynamicTest(
                "rozdanie seed=" + f.seed + " (" + f.bots[0] + " vs " + f.bots[1] + ")", () -> replay(f)));
    }

    private void replay(RoundFixture f) {
        ThousandRound round = ThousandRound.fromHands(cards(f.hands[0]), cards(f.hands[1]),
                cards(f.musiki[0]), cards(f.musiki[1]), f.dealer);
        AuctionHeuristic auction = new AuctionHeuristic();
        HeuristicCardPlayer heuristic = new HeuristicCardPlayer();

        // licytacja: heurystyka Javy musi podjąć te same decyzje co Pythonowa
        for (int[] bid : f.bids) {
            assertEquals(bid[0], round.getCurrentPlayer(), "kolejka w licytacji");
            assertEquals(bid[1], auction.chooseBid(round, bid[0]), "odzywka heurystyki");
            round.bid(bid[0], bid[1]);
        }
        int bidder = round.getBidder();
        assertEquals(f.musik, auction.chooseMusik(round, bidder), "wybór musiku");
        round.chooseMusik(bidder, f.musik);
        List<Card> discard = auction.chooseDiscard(round, bidder);
        assertArrayEquals(f.discard, discard.stream().mapToInt(Card::id).toArray(), "odłożone karty");
        round.discard(bidder, discard);
        assertEquals(f.contract, auction.chooseDeclaration(round, bidder), "deklaracja");
        round.declare(bidder, f.contract);

        for (Move move : f.moves) {
            int player = round.getCurrentPlayer();
            assertEquals(move.player, player, "kolejka w rozgrywce");
            assertEquals(move.mask, maskString(ObservationEncoder.actionMask(round, player, false)), "maska");
            assertEquals(move.maskForce, maskString(ObservationEncoder.actionMask(round, player, true)),
                    "maska (zawsze melduj)");
            assertObservation(move.obs1, ObservationEncoder.encodeV1(round, player), "obserwacja v1");
            assertObservation(move.obs2, ObservationEncoder.encodeV2(round, player), "obserwacja v2");
            if ("heuristic".equals(f.bots[player])) {
                assertEquals(move.card, heuristic.chooseCard(round, player).id(), "ruch bota heurystycznego");
            }
            round.playCard(player, Card.fromId(move.card));
        }

        assertEquals(GamePhase.FINISHED, round.getPhase());
        assertArrayEquals(f.scores, new int[]{
                round.roundPoints(0), round.roundPoints(1),
                round.getCardPoints(0), round.getCardPoints(1),
                round.getMeldPoints(0), round.getMeldPoints(1),
                round.getTricksWon(0), round.getTricksWon(1)}, "punkty rozdania");
        assertArrayEquals(f.deltas, round.scoreDeltas(), "rozliczenie");
        assertArrayEquals(f.deltasBarrel, round.scoreDeltas(new int[]{800, 800}, true), "rozliczenie z beczką");
    }

    private static void assertObservation(float[] expected, float[] actual, String what) {
        assertEquals(expected.length, actual.length, what + " - rozmiar");
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i], OBS_TOLERANCE, what + " - cecha nr " + i);
        }
    }

    private static String maskString(boolean[] mask) {
        StringBuilder sb = new StringBuilder();
        for (boolean m : mask) {
            sb.append(m ? '1' : '0');
        }
        return sb.toString();
    }

    private static List<Card> cards(int[] ids) {
        return Arrays.stream(ids).mapToObj(Card::fromId).toList();
    }

    // Parser prostego formatu tekstowego (bez zależności od biblioteki JSON)

    private static final class Move {
        int player;
        int card;
        String mask;
        String maskForce;
        float[] obs1;
        float[] obs2;
    }

    private static final class RoundFixture {
        long seed;
        int dealer;
        int[][] hands = new int[2][];
        int[][] musiki = new int[2][];
        List<int[]> bids = new ArrayList<>();
        int musik;
        int[] discard;
        int contract;
        String[] bots;
        List<Move> moves = new ArrayList<>();
        int[] scores;
        int[] deltas;
        int[] deltasBarrel;
    }

    private static List<RoundFixture> loadFixtures() throws IOException {
        InputStream stream = CompatibilityTest.class.getResourceAsStream("/compat/rounds.txt");
        assertNotNull(stream, "Brak pliku compat/rounds.txt - wygeneruj go export_compat_fixtures.py");
        List<RoundFixture> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            RoundFixture current = null;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank() || line.startsWith("#")) {
                    continue;
                }
                String[] t = line.split(" ");
                String[] rest = Arrays.copyOfRange(t, 1, t.length);
                switch (t[0]) {
                    case "ROUND" -> {
                        current = new RoundFixture();
                        current.seed = Long.parseLong(t[1]);
                        current.dealer = Integer.parseInt(t[2]);
                    }
                    case "HAND0" -> current.hands[0] = ints(rest);
                    case "HAND1" -> current.hands[1] = ints(rest);
                    case "MUSIK0" -> current.musiki[0] = ints(rest);
                    case "MUSIK1" -> current.musiki[1] = ints(rest);
                    case "BIDS" -> {
                        for (String bid : rest) {
                            String[] pa = bid.split(":");
                            current.bids.add(new int[]{Integer.parseInt(pa[0]), Integer.parseInt(pa[1])});
                        }
                    }
                    case "MUSIK" -> current.musik = Integer.parseInt(t[1]);
                    case "DISCARD" -> current.discard = ints(rest);
                    case "CONTRACT" -> current.contract = Integer.parseInt(t[1]);
                    case "BOTS" -> current.bots = rest;
                    case "MOVE" -> {
                        Move move = new Move();
                        move.player = Integer.parseInt(t[1]);
                        move.card = Integer.parseInt(t[2]);
                        move.mask = t[3];
                        move.maskForce = t[4];
                        move.obs1 = floats(t[5]);
                        move.obs2 = floats(t[6]);
                        current.moves.add(move);
                    }
                    case "SCORES" -> current.scores = ints(rest);
                    case "DELTAS" -> current.deltas = ints(rest);
                    case "DELTAS_BARREL" -> current.deltasBarrel = ints(rest);
                    case "END" -> result.add(current);
                    default -> throw new IllegalStateException("Nieznany wpis: " + t[0]);
                }
            }
        }
        return result;
    }

    private static int[] ints(String[] values) {
        return Arrays.stream(values).filter(v -> !v.isEmpty()).mapToInt(Integer::parseInt).toArray();
    }

    private static float[] floats(String csv) {
        String[] parts = csv.split(",");
        float[] result = new float[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = Float.parseFloat(parts[i]);
        }
        return result;
    }
}
