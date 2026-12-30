package br.com.fiap.restaurante_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para troca exclusiva de senha do usuário")
public record TrocaSenhaRequestDTO(
        @Schema(description = "Senha atual cadastrada do usuário", example = "Senha@123", format = "password")
        @NotBlank(message = "A senha atual é obrigatória")
        String senhaAtual,

        @Schema(description = "Nova senha desejada (8 a 60 caracteres)", example = "NovaSenha@456", format = "password")
        @NotBlank(message = "A nova senha é obrigatória")
        @Size(min = 8, max = 60, message = "A nova senha deve ter entre 8 e 60 caracteres")
        String novaSenha
) {
}
