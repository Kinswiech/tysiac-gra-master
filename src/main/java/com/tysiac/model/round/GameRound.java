package com.tysiac.model.round;

import com.tysiac.model.BaseEntity;
import com.tysiac.model.match.GameMatch;
import com.tysiac.model.match.Seat;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

// Rozliczone rozdanie z rozbiciem punktów (tabela wyników).
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "game_round")
public class GameRound extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private GameMatch match;

    @Column(name = "round_number", nullable = false)
    private int roundNumber;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private Seat dealer;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private Seat bidder;

    @Column(nullable = false)
    private int contract;

    @Column(name = "contract_made", nullable = false)
    private boolean contractMade;

    @Column(name = "human_card_points", nullable = false)
    private int humanCardPoints;

    @Column(name = "human_meld_points", nullable = false)
    private int humanMeldPoints;

    @Column(name = "agent_card_points", nullable = false)
    private int agentCardPoints;

    @Column(name = "agent_meld_points", nullable = false)
    private int agentMeldPoints;

    @Column(name = "human_delta", nullable = false)
    private int humanDelta;

    @Column(name = "agent_delta", nullable = false)
    private int agentDelta;

    @Column(name = "human_score_after", nullable = false)
    private int humanScoreAfter;

    @Column(name = "agent_score_after", nullable = false)
    private int agentScoreAfter;
}
