package com.tysiac.model.move;

import com.tysiac.model.BaseEntity;
import com.tysiac.model.match.Seat;
import com.tysiac.model.round.GameRound;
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

//Pojedynczy ruch w rozdaniu. Karty zapisane jako id oddzielone przecinkami, kwota dla licytacji/deklaracji,
//numer musiku dla MUSIK
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "game_move")
public class GameMove extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "round_id", nullable = false)
    private GameRound round;

    @Column(nullable = false)
    private int seq;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private Seat actor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "move_type", nullable = false, length = 20)
    private MoveType moveType;

    private Integer amount;

    @Column(length = 50)
    private String cards;
}
