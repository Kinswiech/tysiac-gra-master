package com.tysiac.repository.round;

import com.tysiac.model.match.Seat;
import com.tysiac.model.round.GameRound;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

//Dostęp do tabeli game_round: tabela wyników partii i zapytania do statystyk
public interface GameRoundRepository extends JpaRepository<GameRound, Long> {

    List<GameRound> findByMatchIdOrderByRoundNumberAsc(Long matchId);

    long countByMatchPlayerId(Long playerId);

    long countByMatchPlayerIdAndBidder(Long playerId, Seat bidder);

    long countByMatchPlayerIdAndBidderAndContractMadeTrue(Long playerId, Seat bidder);

    @Query("select coalesce(avg(r.humanDelta), 0) from GameRound r where r.match.player.id = :playerId")
    double averageHumanDelta(@Param("playerId") Long playerId);

    @Query("select coalesce(avg(r.contract), 0) from GameRound r "
            + "where r.match.player.id = :playerId and r.bidder = com.tysiac.model.match.Seat.HUMAN")
    double averageHumanContract(@Param("playerId") Long playerId);
}
