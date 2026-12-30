package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados obrigatórios para cadastro de um novo usuário")
public record UsuarioRequestDTO(
        @Schema(description = "Nome completo do usuário (3 a 100 caracteres)", example = "Maria Silva")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
        String nome,

        @Schema(description = "Endereço de e-mail único do usuário (máximo 255 caracteres)", example = "maria@email.com")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O formato do e-mail é inválido")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
        String email,

        @Schema(description = "Login único de acesso sem espaços em branco (3 a 50 caracteres)", example = "maria.silva")
        @NotBlank(message = "O login é obrigatório")
        @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
        @Pattern(regexp = "^\\S+$", message = "O login não pode conter espaços em branco")
        String login,

        @Schema(description = "Senha de acesso (8 a 60 caracteres)", example = "Senha@123", format = "password")
        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 8, max = 60, message = "A senha deve ter entre 8 e 60 caracteres")
        String senha,

        @Schema(description = "Perfil de acesso do usuário (CLIENTE ou DONO_RESTAURANTE)", example = "CLIENTE")
        @NotNull(message = "O tipo de usuário é obrigatório (CLIENTE ou DONO_RESTAURANTE)")
        TipoUsuario tipo,

        @Schema(description = "Endereço residencial ou comercial do usuário")
        @Valid
        @NotNull(message = "Os dados de endereço são obrigatórios")
        EnderecoDTO endereco
) {
}