package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;

import java.time.LocalDateTime;

public record UsuarioResponseDTO(
        Long id,
        String nome,
        String email,
        String login,
        TipoUsuario tipo,
        EnderecoDTO endereco,
        LocalDateTime dataUltimaAlteracao
) {
}
