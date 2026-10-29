package com.tysiac.agent.onnx;

import com.tysiac.engine.Card;
import com.tysiac.engine.ThousandRound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static com.tysiac.engine.TestCards.card;
import static com.tysiac.engine.TestCards.sampleRoundInPlay;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Agent PPO testowany na sztucznej sieci (bez pliku .onnx).
class OnnxCardPlayerTest {

    // Sieć, która zwraca stałe logity i zapamiętuje ostatnią obserwację.
    private static final class FakeModel implements PolicyModel {
        private final float[] logits;
        private final int version;
        float[] lastObservation;

        FakeModel(float[] logits, int version) {
            this.logits = logits;
            this.version = version;
        }

        @Override
        public float[] logits(float[] observation) {
            lastObservation = observation;
            return logits;
        }

        @Override
        public int observationVersion() {
            return version;
        }
    }

    @Test
    @DisplayName("Wybiera legalną kartę o najwyższym logicie, nielegalne są maskowane")
    void picksBestLegalCard() {
        ThousandRound round = sampleRoundInPlay();
        round.playCard(0, card("KH"));
        float[] logits = new float[24];
        logits[card("AD").id()] = 50f;   // najwyższy, ale nielegalny (trzeba dołożyć kiera)
        logits[card("9H").id()] = -3f;
        FakeModel model = new FakeModel(logits, 2);

        Card chosen = new OnnxCardPlayer(model, "test").chooseCard(round, 1);

        assertEquals(card("9H"), chosen);
        assertEquals(ObservationEncoder.SIZE_V2, model.lastObservation.length);
    }

    @Test
    @DisplayName("Model v2 stosuje regułę 'zawsze melduj'")
    void v2ForcesMeld() {
        ThousandRound round = sampleRoundInPlay();
        round.playCard(0, card("AH"));
        round.playCard(1, card("9H"));  // gracz 0 bierze lewę i wychodzi w drugiej lewie
        float[] logits = new float[24];
        logits[card("AC").id()] = 10f;  // model woli asa, ale może zameldować

        Card v2 = new OnnxCardPlayer(new FakeModel(logits, 2), "v2").chooseCard(round, 0);
        Card v1 = new OnnxCardPlayer(new FakeModel(logits, 1), "v1").chooseCard(round, 0);

        assertTrue(round.canMeld(0, v2), "v2 musi zameldować");
        assertEquals(card("AC"), v1);
    }

    @Test
    @DisplayName("Rozmiar wejścia modelu wyznacza wersję obserwacji")
    void detectsObservationVersion() {
        assertEquals(1, ObservationEncoder.versionForSize(145));
        assertEquals(2, ObservationEncoder.versionForSize(205));
    }

    @Test
    @DisplayName("Musik w ciemno: karty niewybranego musiku nie trafiają do obserwacji")
    void hiddenMusikIsNotObserved() {
        ThousandRound round = sampleRoundInPlay();
        float[] open = ObservationEncoder.encode(round, 1, 2, false);
        float[] hidden = ObservationEncoder.encode(round, 1, 2, true);
        int outOffset = 3 * 24;

        round.getDeadCards().forEach(c -> {
            assertEquals(1f, open[outOffset + c.id()]);
            assertEquals(0f, hidden[outOffset + c.id()]);
        });
        assertTrue(!round.getDeadCards().isEmpty());
    }
}
