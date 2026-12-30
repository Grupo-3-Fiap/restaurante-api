package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Dados resumidos do usuário autenticado")
public record UsuarioLogadoDTO(
        @Schema(description = "Identificador único do usuário", example = "1")
        Long id,

        @Schema(description = "Nome completo do usuário", example = "Maria Silva")
        String nome,

        @Schema(description = "Login de acesso do usuário", example = "maria.silva")
        String login,

        @Schema(description = "Perfil de acesso do usuário", example = "CLIENTE")
        TipoUsuario tipo
) {
}
