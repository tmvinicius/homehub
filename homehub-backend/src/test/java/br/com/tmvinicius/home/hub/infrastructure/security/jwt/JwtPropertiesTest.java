package br.com.tmvinicius.home.hub.infrastructure.security.jwt;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtPropertiesTest {

    private static final String VALID_SECRET = "0123456789abcdef0123456789abcdef";

    @Test
    void shouldCreatePropertiesWhenSecretAndExpirationAreValid() {
        JwtProperties properties = assertDoesNotThrow(() -> new JwtProperties(VALID_SECRET, 86400000L));

        assertAll(
                () -> assertEquals(VALID_SECRET, properties.secret()),
                () -> assertEquals(86400000L, properties.expiration())
        );
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenSecretIsNull() {
        assertThrows(IllegalStateException.class, () -> new JwtProperties(null, 86400000L));
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenSecretIsBlank() {
        assertThrows(IllegalStateException.class, () -> new JwtProperties("   ", 86400000L));
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenSecretIsShorterThan32Bytes() {
        assertThrows(IllegalStateException.class, () -> new JwtProperties("short-secret", 86400000L));
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenExpirationIsZero() {
        assertThrows(IllegalStateException.class, () -> new JwtProperties(VALID_SECRET, 0));
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenExpirationIsNegative() {
        assertThrows(IllegalStateException.class, () -> new JwtProperties(VALID_SECRET, -1));
    }
}
