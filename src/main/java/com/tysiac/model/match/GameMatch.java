package com.tysiac.model.match;

import com.tysiac.model.BaseEntity;
import com.tysiac.model.aimodel.AiModel;
import com.tysiac.model.player.Player;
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

import java.time.LocalDateTime;

//Partia do 1000 punktów: człowiek kontra agent
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "game_match")
public class GameMatch extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id", nullable = false)
    private Player player;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ai_model_id")
    private AiModel aiModel;

    @Column(name = "agent_name", nullable = false, length = 100)
    private String agentName;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 20)
    private MatchStatus status = MatchStatus.IN_PROGRESS;

    @Column(name = "human_score", nullable = false)
    private int humanScore;

    @Column(name = "agent_score", nullable = false)
    private int agentScore;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(length = 10)
    private Seat winner;

    @Column(name = "rounds_played", nullable = false)
    private int roundsPlayed;

    @Column(name = "finished_at")
    private LocalDateTime finishedAt;
}
