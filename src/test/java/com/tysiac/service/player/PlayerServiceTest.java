package com.tysiac.service.player;

import com.tysiac.exception.ConflictException;
import com.tysiac.exception.NotFoundException;
import com.tysiac.exception.UnauthorizedException;
import com.tysiac.model.player.Player;
import com.tysiac.model.player.PlayerMapper;
import com.tysiac.model.player.dto.CreatePlayerRequest;
import com.tysiac.model.player.dto.PlayerDto;
import com.tysiac.repository.player.PlayerRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlayerServiceTest {

    @Mock
    private PlayerRepository repository;

    @Spy
    private PlayerMapper mapper = new PlayerMapper();

    @Spy
    private PasswordHasher hasher = new PasswordHasher();

    @InjectMocks
    private PlayerService service;

    @Test
    @DisplayName("Rejestracja zapisuje skrót hasła, nie samo hasło (bez spacji na brzegach nicku)")
    void registersPlayer() {
        when(repository.existsByNicknameIgnoreCase("Kinga")).thenReturn(false);
        when(repository.save(any(Player.class))).thenAnswer(inv -> inv.getArgument(0));

        PlayerDto result = service.register(new CreatePlayerRequest("  Kinga ", "tajne123"));

        ArgumentCaptor<Player> saved = ArgumentCaptor.forClass(Player.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().getNickname()).isEqualTo("Kinga");
        assertThat(saved.getValue().getPasswordHash()).startsWith("pbkdf2$").doesNotContain("tajne123");
        assertThat(result.guest()).isFalse();
    }

    @Test
    @DisplayName("Zajęty nick -> konflikt (409)")
    void rejectsTakenNickname() {
        when(repository.existsByNicknameIgnoreCase("Kinga")).thenReturn(true);

        assertThatThrownBy(() -> service.register(new CreatePlayerRequest("Kinga", "tajne123")))
                .isInstanceOf(ConflictException.class);
        verify(repository, never()).save(any());
    }

    @Test
    @DisplayName("Nicki gości są zarezerwowane")
    void rejectsGuestPrefix() {
        assertThatThrownBy(() -> service.register(new CreatePlayerRequest("Gość-1234", "tajne123")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Logowanie poprawnym hasłem zwraca konto, złym - 401")
    void logsIn() {
        Player kinga = new Player("Kinga", hasher.hash("tajne123"));
        when(repository.findByNicknameIgnoreCase("kinga")).thenReturn(Optional.of(kinga));

        assertThat(service.login(new CreatePlayerRequest("kinga", "tajne123")).nickname()).isEqualTo("Kinga");
        assertThatThrownBy(() -> service.login(new CreatePlayerRequest("kinga", "zlehaslo")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    @DisplayName("Na konto gościa nie da się zalogować hasłem")
    void guestCannotLogIn() {
        when(repository.findByNicknameIgnoreCase("Gość-1234")).thenReturn(Optional.of(new Player("Gość-1234")));

        assertThatThrownBy(() -> service.login(new CreatePlayerRequest("Gość-1234", "cokolwiek")))
                .isInstanceOf(UnauthorizedException.class);
    }

    @Test
    @DisplayName("Gość dostaje wolny nick z przedrostkiem Gość-")
    void createsGuest() {
        when(repository.existsByNicknameIgnoreCase(anyString())).thenReturn(false);
        when(repository.save(any(Player.class))).thenAnswer(inv -> inv.getArgument(0));

        PlayerDto guest = service.createGuest();

        assertThat(guest.nickname()).startsWith("Gość-").hasSize(9);
        assertThat(guest.guest()).isTrue();
    }

    @Test
    @DisplayName("Nieistniejący gracz -> 404")
    void missingPlayer() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(5L)).isInstanceOf(NotFoundException.class);
    }
}
