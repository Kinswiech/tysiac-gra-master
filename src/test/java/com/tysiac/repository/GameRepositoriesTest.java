package com.tysiac.repository;

import com.tysiac.config.JpaAuditingConfig;
import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.MatchStatus;
import com.tysiac.model.match.Seat;
import com.tysiac.model.player.Player;
import com.tysiac.model.round.GameRound;
import com.tysiac.repository.match.GameMatchRepository;
import com.tysiac.repository.player.PlayerRepository;
import com.tysiac.repository.round.GameRoundRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

// Zapytania repozytoriów na schemacie z migracji Liquibase.
@DataJpaTest
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import(JpaAuditingConfig.class)
class GameRepositoriesTest {

    @Autowired
    private PlayerRepository playerRepository;
    @Autowired
    private GameMatchRepository matchRepository;
    @Autowired
    private GameRoundRepository roundRepository;
    @Autowired
    private TestEntityManager entityManager;

    private GameMatch match;

    @BeforeEach
    void setUp() {
        Player player = playerRepository.save(new Player("Kinga"));
        match = new GameMatch();
        match.setPlayer(player);
        match.setAgentName("agent");
        match.setStatus(MatchStatus.IN_PROGRESS);
        match = matchRepository.save(match);
        round(3, Seat.AGENT, true, 100, 40);
        round(1, Seat.HUMAN, true, 120, 120);
        round(2, Seat.HUMAN, false, 140, -140);
    }

    @Test
    @DisplayName("Nick jest unikalny bez względu na wielkość liter")
    void findsNicknameIgnoringCase() {
        assertThat(playerRepository.findByNicknameIgnoreCase("kinga")).isPresent();
    }

    @Test
    @DisplayName("Rozdania partii wracają w kolejności numerów - tabela wyników")
    void roundsInOrder() {
        List<GameRound> rounds = roundRepository.findByMatchIdOrderByRoundNumberAsc(match.getId());

        assertThat(rounds).extracting(GameRound::getRoundNumber).containsExactly(1, 2, 3);
        assertThat(rounds).extracting(GameRound::getHumanDelta).containsExactly(120, -140, 40);
    }

    @Test
    @DisplayName("Statystyki: liczenie partii i skuteczność kontraktów gracza")
    void playerStatsQueries() {
        Long playerId = match.getPlayer().getId();
        assertThat(matchRepository.countByPlayerIdAndStatus(playerId, MatchStatus.IN_PROGRESS)).isEqualTo(1);
        assertThat(matchRepository.countByPlayerIdAndStatusAndWinner(playerId, MatchStatus.FINISHED, Seat.HUMAN)).isZero();
        assertThat(matchRepository.findTop20ByPlayerIdOrderByCreatedAtDesc(playerId)).hasSize(1);
        assertThat(roundRepository.countByMatchPlayerId(playerId)).isEqualTo(3);
        assertThat(roundRepository.countByMatchPlayerIdAndBidder(playerId, Seat.HUMAN)).isEqualTo(2);
        assertThat(roundRepository.countByMatchPlayerIdAndBidderAndContractMadeTrue(playerId, Seat.HUMAN)).isEqualTo(1);
        assertThat(roundRepository.averageHumanContract(playerId)).isEqualTo(130.0);
        assertThat(roundRepository.averageHumanDelta(playerId)).isCloseTo(6.67, org.assertj.core.data.Offset.offset(0.01));
    }

    @Test
    @DisplayName("Usunięcie partii kasuje jej rozdania (kaskada z Liquibase)")
    void cascadesRounds() {
        // usuwamy samą partię "z pominięciem" encji rozdań w pamięci - kasuje je baza (ON DELETE CASCADE)
        entityManager.flush();
        entityManager.clear();
        matchRepository.deleteById(match.getId());
        entityManager.flush();
        entityManager.clear();

        assertThat(roundRepository.findByMatchIdOrderByRoundNumberAsc(match.getId())).isEmpty();
    }

    private void round(int number, Seat bidder, boolean made, int contract, int humanDelta) {
        GameRound round = new GameRound();
        round.setMatch(match);
        round.setRoundNumber(number);
        round.setDealer(Seat.AGENT);
        round.setBidder(bidder);
        round.setContract(contract);
        round.setContractMade(made);
        round.setHumanDelta(humanDelta);
        roundRepository.save(round);
    }
}
