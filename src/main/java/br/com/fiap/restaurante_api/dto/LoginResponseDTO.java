package br.com.fiap.restaurante_api.dto;

public record LoginResponseDTO(
        String mensagem,
        UsuarioLogadoDTO usuario
) {
}
