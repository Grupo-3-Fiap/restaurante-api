package br.com.fiap.restaurante_api.exception.handler;

import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.exception.UsuarioNaoEncontradoException;
import jakarta.servlet.http.HttpServletRequest;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.Locale;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<ProblemDetail> handleEmailJaCadastrado(
            EmailJaCadastradoException exception,
            HttpServletRequest request
    ) {
        return conflict(
                exception.getMessage(),
                "https://api.restaurante.com/erros/email-ja-cadastrado",
                request
        );
    }

    @ExceptionHandler(LoginJaCadastradoException.class)
    public ResponseEntity<ProblemDetail> handleLoginJaCadastrado(
            LoginJaCadastradoException exception,
            HttpServletRequest request
    ) {
        return conflict(
                exception.getMessage(),
                "https://api.restaurante.com/erros/login-ja-cadastrado",
                request
        );
    }

    @ExceptionHandler(UsuarioNaoEncontradoException.class)
    public ResponseEntity<ProblemDetail> handleUsuarioNaoEncontrado(
            UsuarioNaoEncontradoException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.NOT_FOUND,
                exception.getMessage()
        );
        problem.setType(URI.create("https://api.restaurante.com/erros/usuario-nao-encontrado"));
        problem.setTitle("Usuário não encontrado");
        problem.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ProblemDetail> handleCredenciaisInvalidas(
            CredenciaisInvalidasException exception,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage()
        );
        problem.setType(URI.create("https://api.restaurante.com/erros/credenciais-invalidas"));
        problem.setTitle("Credenciais inválidas");
        problem.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(problem);

    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {
        String constraintName = findConstraintName(exception);
        if (isConstraint(constraintName, "uk_usuario_email")) {
            return conflict(
                    "E-mail já cadastrado",
                    "https://api.restaurante.com/erros/email-ja-cadastrado",
                    request
            );
        }
        if (isConstraint(constraintName, "uk_usuario_login")) {
            return conflict(
                    "Login já cadastrado",
                    "https://api.restaurante.com/erros/login-ja-cadastrado",
                    request
            );
        }
        throw exception;
    }

    private ResponseEntity<ProblemDetail> conflict(
            String detail,
            String type,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail);
        problem.setType(URI.create(type));
        problem.setTitle(detail);
        problem.setInstance(URI.create(request.getRequestURI()));
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
    }

    private boolean isConstraint(String constraintName, String expectedName) {
        if (constraintName == null) {
            return false;
        }
        String normalized = constraintName.toLowerCase(Locale.ROOT);
        String expected = expectedName.toLowerCase(Locale.ROOT);
        return normalized.equals(expected) || normalized.endsWith("." + expected);
    }

    private String findConstraintName(Throwable exception) {
        for (Throwable cause = exception; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation) {
                return violation.getConstraintName();
            }
        }
        return null;
    }

}
