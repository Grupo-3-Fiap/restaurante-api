package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.dto.LoginRequestDTO;
import br.com.fiap.restaurante_api.dto.LoginResponseDTO;
import br.com.fiap.restaurante_api.service.AuthService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController implements AuthApiDoc {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Override
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO dto) {
        logger.info("POST /api/v1/auth/login");
        return ResponseEntity.ok(authService.autenticar(dto));
    }
}
