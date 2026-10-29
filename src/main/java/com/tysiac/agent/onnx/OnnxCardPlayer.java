package com.tysiac.agent.onnx;

import com.tysiac.agent.CardPlayer;
import com.tysiac.engine.Card;
import com.tysiac.engine.ThousandRound;


// Agent PPO: koduje obserwację jak w treningu, liczy logity siecią z pliku ONNX, nakłada maskę legalnych ruchów MaskablePPO
public class OnnxCardPlayer implements CardPlayer {

    private final PolicyModel model;
    private final boolean forceMeld;
    private final String name;
    private final boolean hiddenMusik;

    public OnnxCardPlayer(PolicyModel model, String name) {
        this(model, name, false);
    }

    public OnnxCardPlayer(PolicyModel model, String name, boolean hiddenMusik) {
        this.model = model;
        this.hiddenMusik = hiddenMusik;
        this.forceMeld = model.observationVersion() >= 2;
        this.name = name;
    }

    //Jeden ruch agenta PPO:
    // 1. maska legalnych kart
    // 2. obserwacja stołu z perspektywy agenta i jej przejście przez sieć
    // 3. wybór legalnej karty z najwyższym logitem
    @Override
    public Card chooseCard(ThousandRound round, int player) {
        boolean[] mask = ObservationEncoder.actionMask(round, player, forceMeld);
        float[] logits = model.logits(ObservationEncoder.encode(round, player, model.observationVersion(), hiddenMusik));
        int best = -1;
        for (int id = 0; id < mask.length; id++) {
            if (mask[id] && (best < 0 || logits[id] > logits[best])) {
                best = id;
            }
        }
        //awaryjnie, bo brak legalnych akcji w masce nie powinien się zdarzyć
        return best >= 0 ? Card.fromId(best) : round.legalMoves(player).getFirst();
    }

    @Override
    public String name() {
        return name;
    }
}
