package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;

public record UsuarioLogadoDTO(
        Long id,
        String nome,
        String login,
        TipoUsuario tipo
) {
}
