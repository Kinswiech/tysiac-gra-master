package com.tysiac.model.player;

import com.tysiac.model.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

//Gracz, konto z nickiem i hasłem albo gość
@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "player")
public class Player extends BaseEntity {

    @Column(nullable = false, unique = true, length = 20)
    private String nickname;

    @Column(name = "password_hash", length = 200)
    private String passwordHash;

    //Konto gościa
    public Player(String nickname) {
        this.nickname = nickname;
    }

    //Konto z hasłem
    public Player(String nickname, String passwordHash) {
        this.nickname = nickname;
        this.passwordHash = passwordHash;
    }

    public boolean isGuest() {
        return passwordHash == null;
    }
}
