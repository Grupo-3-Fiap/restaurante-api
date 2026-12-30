package br.com.fiap.restaurante_api.dto;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados para atualização cadastral de um usuário existente (não altera a senha)")
public record UsuarioAtualizacaoDTO(
        @Schema(description = "Nome completo atualizado do usuário (3 a 100 caracteres)", example = "Maria Oliveira")
        @NotBlank(message = "O nome é obrigatório")
        @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres")
        String nome,

        @Schema(description = "Endereço de e-mail único atualizado (máximo 255 caracteres)", example = "maria.oliveira@email.com")
        @NotBlank(message = "O e-mail é obrigatório")
        @Email(message = "O formato do e-mail é inválido")
        @Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres")
        String email,

        @Schema(description = "Login único atualizado sem espaços em branco (3 a 50 caracteres)", example = "maria.oliveira")
        @NotBlank(message = "O login é obrigatório")
        @Pattern(regexp = "^\\S+$", message = "O login não pode conter espaços em branco")
        @Size(min = 3, max = 50, message = "O login deve ter entre 3 e 50 caracteres")
        String login,

        @Schema(description = "Perfil de acesso do usuário (CLIENTE ou DONO_RESTAURANTE)", example = "DONO_RESTAURANTE")
        @NotNull(message = "O tipo de usuário é obrigatório (CLIENTE ou DONO_RESTAURANTE)")
        TipoUsuario tipo,

        @Schema(description = "Endereço atualizado do usuário")
        @Valid
        @NotNull(message = "Os dados de endereço são obrigatórios")
        EnderecoDTO endereco
) {
}
