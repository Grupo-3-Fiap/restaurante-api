package br.com.fiap.restaurante_api.exception;

public class LoginJaCadastradoException extends RuntimeException {
    public LoginJaCadastradoException(String message) {
        super(message);
    }
}
