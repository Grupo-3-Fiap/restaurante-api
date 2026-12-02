package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsarioRequestDTO(
        @NotBlank(message = "O nome é obrigatorio")
        String nome,

        @NotBlank(message = "O email é obrigatorio")
        String email,

        @NotBlank(message = "não pode ser um campo vazio")
        @Size(min = 3, max = 50, message = "Deve ter entre 3 a 50 caracteres")
        @Pattern(regexp = "^\\S+$", message = "Não pode conter espaço")
        String login,

        @NotBlank(message = "Não pode ser um campo vazio")
        @Size(min = 8, max = 60, message = "Deve ter entre 8 a 60 caracteres")
        String senha,

        @NotNull(message = "Escolha o tipo")
        TipoUsuario tipo,

        @Valid @NotNull(message = "O campo não pode estar vaizo")
        EnderecoDTO endereco
) {
}
