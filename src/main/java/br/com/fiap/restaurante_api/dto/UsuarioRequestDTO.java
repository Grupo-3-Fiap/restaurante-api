package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UsuarioRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
        String nome,

        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O formato do e-mail é inválido")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
        String email,

        @NotBlank(message = "O login é obrigatório")
        @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
        @Pattern(regexp = "^\\S+$", message = "O login não pode conter espaços em branco")
        String login,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, max = 60, message = "A senha deve ter entre 8 e 60 caracteres")
        String senha,

        @NotNull(message = "O tipo de usuário é obrigatório (CLIENTE ou DONO_RESTAURANTE)")
        TipoUsuario tipo,

        @Valid
        @NotNull(message = "Os dados de endereço são obrigatórios")
        EnderecoDTO endereco
) {
}