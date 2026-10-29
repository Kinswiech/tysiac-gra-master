package com.tysiac.agent;

import com.tysiac.engine.Card;
import com.tysiac.engine.ThousandRound;


//Strategia rozgrywki kartami (regułowa albo wytrenowany model).
public interface CardPlayer {

    Card chooseCard(ThousandRound round, int player);

    String name();
}
