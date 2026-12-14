package br.com.fiap.restaurante_api.exception.handler;

import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.exception.UsuarioNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import java.sql.SQLException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.converter.HttpMessageNotReadableException;


import static org.mockito.Mockito.mock;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void mapeiaEmailDuplicadoParaConflito() {
        ProblemDetail problem = handler.handleEmailJaCadastrado(
                new EmailJaCadastradoException("E-mail já cadastrado"),
                request()
        ).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("E-mail já cadastrado");
        assertThat(problem.getTitle()).isEqualTo("E-mail já cadastrado");
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/email-ja-cadastrado");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/users");
    }

    @Test
    void mapeiaLoginDuplicadoParaConflito() {
        ProblemDetail problem = handler.handleLoginJaCadastrado(
                new LoginJaCadastradoException("Login já cadastrado"),
                request()
        ).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("Login já cadastrado");
        assertThat(problem.getTitle()).isEqualTo("Login já cadastrado");
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/login-ja-cadastrado");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/users");
    }

    @Test
    void mapeiaUsuarioNaoEncontradoParaProblemDetail404() {
        var response = handler.handleUsuarioNaoEncontrado(
                new UsuarioNaoEncontradoException(),
                request()
        );
        ProblemDetail problem = response.getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(problem).isNotNull();
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/usuario-nao-encontrado");
        assertThat(problem.getTitle()).isEqualTo("Usuário não encontrado");
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value());
        assertThat(problem.getDetail()).isEqualTo("Usuário não encontrado");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/users");
    }

    @Test
    void mapeiaCredenciaisInvalidasParaProblemDetail401() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/auth/login");

        var response = handler.handleCredenciaisInvalidas(
                new CredenciaisInvalidasException("Login ou senha inválidos"),
                request
        );
        ProblemDetail problem = response.getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(problem).isNotNull();
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/credenciais-invalidas");
        assertThat(problem.getTitle()).isEqualTo("Credenciais inválidas");
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(problem.getDetail()).isEqualTo("Login ou senha inválidos");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/auth/login");
    }

    @Test
    void mapeiaViolacaoDaConstraintDeEmailParaConflito() {
        var causa = new ConstraintViolationException(
                "duplicate email",
                new SQLException("duplicate"),
                "usuario.uk_usuario_email"
        );
        var exception = new DataIntegrityViolationException("constraint violation", causa);

        ProblemDetail problem = handler.handleDataIntegrityViolation(exception, request()).getBody();

        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.CONFLICT.value());
        assertThat(problem.getDetail()).isEqualTo("E-mail já cadastrado");
    }

    @Test
    void mapeiaViolacaoDaConstraintDeLoginParaConflito() {
        var causa = new ConstraintViolationException(
                "duplicate login",
                new SQLException("duplicate"),
                "usuario.uk_usuario_login"
        );
        var exception = new DataIntegrityViolationException("constraint violation", causa);

        ProblemDetail problem = handler.handleDataIntegrityViolation(exception, request()).getBody();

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

        assertThatThrownBy(() -> handler.handleDataIntegrityViolation(exception, request()))
                .isSameAs(exception);
    }

    @Test
    void mapeiaCredenciaisInvalidasParaProblemDetail401() {
        var response = handler.handleCredenciaisInvalidas(
                new CredenciaisInvalidasException("Senha atual incorreta"),
                request()
        );
        ProblemDetail problem = response.getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(problem).isNotNull();
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/credenciais-invalidas");
        assertThat(problem.getTitle()).isEqualTo("Credenciais inválidas");
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.UNAUTHORIZED.value());
        assertThat(problem.getDetail()).isEqualTo("Senha atual incorreta");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/users");
    }

    @Test
    void mapeiaJsonMalformadoParaProblemDetail400() {
        var exception = new HttpMessageNotReadableException(
                "JSON parse error",
                mock(HttpInputMessage.class)
        );

        var response = handler.handleHttpMessageNotReadable(exception, request());
        ProblemDetail problem = response.getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(problem).isNotNull();
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/dados-invalidos");
        assertThat(problem.getTitle()).isEqualTo("Dados inválidos");
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value());
        assertThat(problem.getDetail()).isEqualTo("Corpo da requisição inválido ou JSON malformado");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/users");
    }

    @Test
    void mapeiaErroInesperadoParaProblemDetail500SemVazarDetalhes() {
        var response = handler.handleUnexpectedException(
                new RuntimeException("Erro sensível de infraestrutura"),
                request()
        );
        ProblemDetail problem = response.getBody();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(problem).isNotNull();
        assertThat(problem.getType().toString())
                .isEqualTo("https://api.restaurante.com/erros/erro-interno");
        assertThat(problem.getTitle()).isEqualTo("Erro interno");
        assertThat(problem.getStatus()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR.value());
        assertThat(problem.getDetail()).isEqualTo("Ocorreu um erro interno inesperado");
        assertThat(problem.getDetail()).doesNotContain("Erro sensível");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/v1/users");
    }

    private HttpServletRequest request() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/v1/users");
        return request;
    }
}
