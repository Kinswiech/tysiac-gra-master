package com.tysiac.service.player;

import com.tysiac.exception.ConflictException;
import com.tysiac.exception.NotFoundException;
import com.tysiac.exception.UnauthorizedException;
import com.tysiac.model.player.Player;
import com.tysiac.model.player.PlayerMapper;
import com.tysiac.model.player.dto.CreatePlayerRequest;
import com.tysiac.model.player.dto.PlayerDto;
import com.tysiac.repository.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.ThreadLocalRandom;


// Konta graczy: rejestracja i logowanie (nick + hasło) albo gra jako gość.
@Service
@RequiredArgsConstructor
public class PlayerService {

    static final String GUEST_PREFIX = "Gość-";
    private static final int GUEST_ATTEMPTS = 20;

    private final PlayerRepository repository;
    private final PlayerMapper mapper;
    private final PasswordHasher hasher;

    // Zakłada konto; nick musi być wolny (bez względu na wielkość liter).
    @Transactional
    public PlayerDto register(CreatePlayerRequest request) {
        String nickname = request.nickname().trim();
        if (nickname.regionMatches(true, 0, GUEST_PREFIX, 0, GUEST_PREFIX.length())) {
            throw new IllegalArgumentException("Nick zaczynający się od \"" + GUEST_PREFIX + "\" jest zarezerwowany dla gości");
        }
        if (repository.existsByNicknameIgnoreCase(nickname)) {
            throw new ConflictException("Nick " + nickname + " jest już zajęty");
        }
        return mapper.toDto(repository.save(new Player(nickname, hasher.hash(request.password()))));
    }

    // Logowanie nickiem i hasłem; ten sam komunikat dla złego nicku i hasła.
    @Transactional(readOnly = true)
    public PlayerDto login(CreatePlayerRequest request) {
        return repository.findByNicknameIgnoreCase(request.nickname().trim())
                .filter(player -> hasher.matches(request.password(), player.getPasswordHash()))
                .map(mapper::toDto)
                .orElseThrow(() -> new UnauthorizedException("Nieprawidłowy nick lub hasło"));
    }

    // Gość dostaje wolny nick "Gość-1234"; jego partie i statystyki zapisują się jak każdego gracza.
    @Transactional
    public PlayerDto createGuest() {
        for (int i = 0; i < GUEST_ATTEMPTS; i++) {
            String nickname = GUEST_PREFIX + ThreadLocalRandom.current().nextInt(1000, 10000);
            if (!repository.existsByNicknameIgnoreCase(nickname)) {
                return mapper.toDto(repository.save(new Player(nickname)));
            }
        }
        throw new IllegalStateException("Nie udało się wygenerować nicku gościa");
    }

    // Gracz po id (404, gdy nie ma).
    @Transactional(readOnly = true)
    public PlayerDto findById(Long id) {
        return mapper.toDto(getEntity(id));
    }

    @Transactional(readOnly = true)
    public Player getEntity(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Nie ma gracza o id " + id));
    }
}
