package com.tysiac.model.round;

import com.tysiac.engine.ThousandMatch;
import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.Seat;
import com.tysiac.model.round.dto.RoundSummaryDto;
import org.springframework.stereotype.Component;

//Mapuje rozliczone rozdanie: z silnika gry do encji i do DTO
@Component
public class RoundMapper {

    private static final int AGENT = Seat.AGENT.index();
    private static final int HUMAN = Seat.HUMAN.index();

    //Podsumowanie z silnika gry, encja do zapisu
    public GameRound toEntity(ThousandMatch.RoundSummary summary, GameMatch match) {
        GameRound round = new GameRound();
        round.setMatch(match);
        round.setRoundNumber(summary.number());
        round.setDealer(Seat.of(summary.dealer()));
        round.setBidder(Seat.of(summary.bidder()));
        round.setContract(summary.contract());
        round.setContractMade(summary.contractMade());
        round.setHumanCardPoints(summary.cardPoints()[HUMAN]);
        round.setHumanMeldPoints(summary.meldPoints()[HUMAN]);
        round.setAgentCardPoints(summary.cardPoints()[AGENT]);
        round.setAgentMeldPoints(summary.meldPoints()[AGENT]);
        round.setHumanDelta(summary.deltas()[HUMAN]);
        round.setAgentDelta(summary.deltas()[AGENT]);
        round.setHumanScoreAfter(summary.scoresAfter()[HUMAN]);
        round.setAgentScoreAfter(summary.scoresAfter()[AGENT]);
        return round;
    }

    //Rozdanie z silnika, wiersz tabeli wyników
    public RoundSummaryDto toDto(ThousandMatch.RoundSummary s) {
        return new RoundSummaryDto(s.number(), Seat.of(s.dealer()), Seat.of(s.bidder()), s.contract(),
                s.contractMade(), s.cardPoints()[HUMAN], s.meldPoints()[HUMAN], s.cardPoints()[AGENT],
                s.meldPoints()[AGENT], s.deltas()[HUMAN], s.deltas()[AGENT], s.scoresAfter()[HUMAN],
                s.scoresAfter()[AGENT]);
    }

    //Rozdanie z bazy, wiersz tabeli wyników
    public RoundSummaryDto toDto(GameRound r) {
        return new RoundSummaryDto(r.getRoundNumber(), r.getDealer(), r.getBidder(), r.getContract(),
                r.isContractMade(), r.getHumanCardPoints(), r.getHumanMeldPoints(), r.getAgentCardPoints(),
                r.getAgentMeldPoints(), r.getHumanDelta(), r.getAgentDelta(), r.getHumanScoreAfter(),
                r.getAgentScoreAfter());
    }
}
