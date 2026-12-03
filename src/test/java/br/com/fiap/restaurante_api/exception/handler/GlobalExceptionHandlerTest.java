package br.com.fiap.restaurante_api.exception.handler;

import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapeiaEmailDuplicadoParaConflito() {
        ProblemDetail problem = handler.handleEmailJaCadastrado(
                new EmailJaCadastradoException("E-mail já cadastrado")
        ).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("E-mail já cadastrado");
    }

    @Test
    void mapeiaLoginDuplicadoParaConflito() {
        ProblemDetail problem = handler.handleLoginJaCadastrado(
                new LoginJaCadastradoException("Login já cadastrado")
        ).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("Login já cadastrado");
    }

    @Test
    void mapeiaViolacaoDaConstraintDeEmailParaConflito() {
        var causa = new ConstraintViolationException(
                "duplicate email",
                new SQLException("duplicate"),
                "uk_usuario_email"
        );
        var exception = new DataIntegrityViolationException("constraint violation", causa);

        ProblemDetail problem = handler.handleDataIntegrityViolation(exception).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("E-mail já cadastrado");
    }

    @Test
    void mapeiaViolacaoDaConstraintDeLoginParaConflito() {
        var causa = new ConstraintViolationException(
                "duplicate login",
                new SQLException("duplicate"),
                "uk_usuario_login"
        );
        var exception = new DataIntegrityViolationException("constraint violation", causa);

        ProblemDetail problem = handler.handleDataIntegrityViolation(exception).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("Login já cadastrado");
    }

    @Test
    void naoMascaraUmaViolacaoDeOutraConstraint() {
        var causa = new ConstraintViolationException(
                "other constraint",
                new SQLException("invalid"),
                "ck_usuario_tipo"
        );
        var exception = new DataIntegrityViolationException("constraint violation", causa);

        assertThatThrownBy(() -> handler.handleDataIntegrityViolation(exception))
                .isSameAs(exception);
    }
}
