package br.com.tmvinicius.home.hub.infrastructure.security.password;

import br.com.tmvinicius.home.hub.domain.model.user.Password;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class BCryptPasswordAdapterTest {

    private BCryptPasswordAdapter adapter;
    private Password rawPassword;

    @BeforeEach
    void setUp() {
        adapter = new BCryptPasswordAdapter(new BCryptPasswordEncoder(4));
        rawPassword = Password.of("Home@123");
    }

    @Test
    void shouldEncodePasswordWhenRawPasswordIsValid() {
        Password encoded = adapter.encode(rawPassword);

        assertAll(
                () -> assertNotEquals(rawPassword.getValue(), encoded.getValue()),
                () -> assertTrue(encoded.getValue().startsWith("$2")),
                () -> assertTrue(adapter.verify(rawPassword, encoded))
        );
    }

    @Test
    void shouldNotVerifyWhenPasswordDoesNotMatchHash() {
        Password encoded = adapter.encode(rawPassword);

        assertFalse(adapter.verify(Password.of("Other@123"), encoded));
    }

    @Test
    void shouldNotThrowWhenVerifyingAgainstDummy() {
        assertDoesNotThrow(() -> adapter.verifyAgainstDummy(rawPassword));
    }
}
