package com.tysiac.service.player;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordHasherTest {

    private final PasswordHasher hasher = new PasswordHasher();

    @Test
    @DisplayName("Skrót pasuje tylko do właściwego hasła")
    void matchesOnlyCorrectPassword() {
        String stored = hasher.hash("tajne123");

        assertThat(hasher.matches("tajne123", stored)).isTrue();
        assertThat(hasher.matches("tajne124", stored)).isFalse();
    }

    @Test
    @DisplayName("Ta sama fraza daje różne skróty (losowa sól)")
    void usesRandomSalt() {
        assertThat(hasher.hash("tajne123")).isNotEqualTo(hasher.hash("tajne123"));
    }

    @Test
    @DisplayName("Brak skrótu (gość) albo zły format nigdy nie pasuje")
    void rejectsMissingHash() {
        assertThat(hasher.matches("x", null)).isFalse();
        assertThat(hasher.matches("x", "bzdura")).isFalse();
    }
}
