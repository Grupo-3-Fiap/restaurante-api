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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import tools.jackson.databind.exc.InvalidFormatException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.Arrays;
import java.util.Map;
import java.net.URI;
import java.util.Locale;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValid(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        var errors = exception.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> Map.of(
                        "campo", error.getField(),
                        "mensagem", error.getDefaultMessage() != null
                                ? error.getDefaultMessage()
                                : "Valor inválido"
                ))
                .toList();

        ProblemDetail problem = buildProblem(
                HttpStatus.BAD_REQUEST,
                "https://api.restaurante.com/erros/dados-invalidos",
                "Dados inválidos",
                "Um ou mais campos estão inválidos",
                request
        );
        problem.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> handleHttpMessageNotReadable(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        String detail = "Corpo da requisição inválido ou JSON malformado";

        if (exception.getCause() instanceof InvalidFormatException invalidFormat
                && invalidFormat.getTargetType() != null
                && invalidFormat.getTargetType().isEnum()) {
            String valoresAceitos = Arrays.toString(invalidFormat.getTargetType().getEnumConstants());
            detail = "Valor inválido '%s'. Valores aceitos: %s"
                    .formatted(invalidFormat.getValue(), valoresAceitos);
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildProblem(
                HttpStatus.BAD_REQUEST,
                "https://api.restaurante.com/erros/dados-invalidos",
                "Dados inválidos",
                detail,
                request
        ));
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException exception,
            HttpServletRequest request
    ) {
        String detail = "Parâmetro '%s' com valor inválido '%s'"
                .formatted(exception.getName(), exception.getValue());

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(buildProblem(
                HttpStatus.BAD_REQUEST,
                "https://api.restaurante.com/erros/dados-invalidos",
                "Dados inválidos",
                detail,
                request
        ));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ProblemDetail> handleNoResourceFound(
            NoResourceFoundException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(buildProblem(
                HttpStatus.NOT_FOUND,
                "https://api.restaurante.com/erros/recurso-nao-encontrado",
                "Recurso não encontrado",
                "A rota solicitada não foi encontrada",
                request
        ));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ProblemDetail> handleMethodNotSupported(
            HttpRequestMethodNotSupportedException exception,
            HttpServletRequest request
    ) {
        String detail = "Método HTTP '%s' não suportado para este recurso"
                .formatted(exception.getMethod());

        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(buildProblem(
                HttpStatus.METHOD_NOT_ALLOWED,
                "https://api.restaurante.com/erros/metodo-nao-permitido",
                "Método não permitido",
                detail,
                request
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpectedException(
            Exception exception,
            HttpServletRequest request
    ) {
        log.error("Erro inesperado ao processar {} {}", request.getMethod(), request.getRequestURI(), exception);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildProblem(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "https://api.restaurante.com/erros/erro-interno",
                "Erro interno",
                "Ocorreu um erro interno inesperado",
                request
        ));
    }

    private ProblemDetail buildProblem(
            HttpStatus status,
            String type,
            String title,
            String detail,
            HttpServletRequest request
    ) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
        problem.setType(URI.create(type));
        problem.setTitle(title);
        problem.setInstance(URI.create(request.getRequestURI()));
        return problem;
    }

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
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(buildProblem(
                HttpStatus.NOT_FOUND,
                "https://api.restaurante.com/erros/usuario-nao-encontrado",
                "Usuário não encontrado",
                exception.getMessage(),
                request
        ));
    }

    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<ProblemDetail> handleCredenciaisInvalidas(
            CredenciaisInvalidasException exception,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(buildProblem(
                HttpStatus.UNAUTHORIZED,
                "https://api.restaurante.com/erros/credenciais-invalidas",
                "Credenciais inválidas",
                exception.getMessage(),
                request
        ));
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
        return handleUnexpectedException(exception, request);
    }

    private ResponseEntity<ProblemDetail> conflict(
            String detail,
            String type,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(buildProblem(
                HttpStatus.CONFLICT,
                type,
                detail,
                detail,
                request
        ));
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
