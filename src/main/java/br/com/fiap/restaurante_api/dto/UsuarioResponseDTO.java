package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Dados públicos retornados para um usuário cadastrado (nunca expõe a senha)")
public record UsuarioResponseDTO(
        @Schema(description = "Identificador único do usuário", example = "1")
        Long id,

        @Schema(description = "Nome completo do usuário", example = "Maria Silva")
        String nome,

        @Schema(description = "Endereço de e-mail do usuário", example = "maria@email.com")
        String email,

        @Schema(description = "Login de acesso do usuário", example = "maria.silva")
        String login,

        @Schema(description = "Perfil de acesso do usuário", example = "CLIENTE")
        TipoUsuario tipo,

        @Schema(description = "Endereço cadastrado do usuário")
        EnderecoDTO endereco,

        @Schema(description = "Data e hora da última alteração do cadastro", example = "2026-04-15T14:30:00")
        LocalDateTime dataUltimaAlteracao
) {
}
