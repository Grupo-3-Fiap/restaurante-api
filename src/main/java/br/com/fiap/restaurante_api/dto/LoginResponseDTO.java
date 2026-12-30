package br.com.fiap.restaurante_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Resposta retornada quando as credenciais de login são válidas")
public record LoginResponseDTO(
        @Schema(description = "Mensagem de confirmação da autenticação", example = "Login válido")
        String mensagem,

        @Schema(description = "Resumo dos dados do usuário autenticado")
        UsuarioLogadoDTO usuario
) {
}
