package br.com.fiap.restaurante_api.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;

class PasswordEncoderConfigTest {

    @Test
    void criaEncoderBcryptQueArmazenaHashVerificavel() {
        PasswordEncoder encoder = new PasswordEncoderConfig().passwordEncoder();

        String hash = encoder.encode("Senha@123");

        assertThat(hash).isNotEqualTo("Senha@123");
        assertThat(hash).startsWith("$2a$");
        assertThat(encoder.matches("Senha@123", hash)).isTrue();
    }
}
