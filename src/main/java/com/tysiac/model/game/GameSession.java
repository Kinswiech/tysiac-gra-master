package com.tysiac.model.game;

import com.tysiac.agent.GameAgent;
import com.tysiac.engine.ThousandMatch;
import com.tysiac.engine.ThousandRound;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.move.MoveRecord;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

//Stan trwającej partii trzymany w pamięci serwera. Do bazy trafiają rozliczone rozdania, ich ruchy i wynik partii.
@Getter
public class GameSession {

    private final Long matchId;
    private final Long playerId;
    private final String playerNickname;
    private final GameAgent agent;
    private final ThousandMatch match;
    private final List<MoveRecord> roundMoves = new ArrayList<>();

    @Setter
    private MatchStatus status = MatchStatus.IN_PROGRESS;

    public GameSession(Long matchId, Long playerId, String playerNickname, GameAgent agent, ThousandMatch match) {
        this.matchId = matchId;
        this.playerId = playerId;
        this.playerNickname = playerNickname;
        this.agent = agent;
        this.match = match;
    }

    //Bieżące rozdanie
    public ThousandRound round() {
        return match.getCurrentRound();
    }
}
