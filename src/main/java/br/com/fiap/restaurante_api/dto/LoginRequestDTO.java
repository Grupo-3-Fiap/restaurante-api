package br.com.fiap.restaurante_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Credenciais de acesso para validação de login")
public record LoginRequestDTO(

        @Schema(description = "Login cadastrado do usuário", example = "maria.silva")
        @NotBlank(message = "O login é obrigatório")
        String login,

        @Schema(description = "Senha cadastrada do usuário", example = "Senha@123", format = "password")
        @NotBlank(message = "A senha é obrigatória")
        String senha
) {
}
