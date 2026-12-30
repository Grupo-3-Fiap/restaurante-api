package br.com.fiap.restaurante_api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Dados de endereço do usuário")
public record EnderecoDTO(

        @Schema(description = "Nome da rua ou avenida (máximo 150 caracteres)", example = "Av. Paulista")
        @NotBlank(message = "O nome da rua não pode estar vazio")
        @Size(max = 150, message = "A rua deve ter no máximo 150 caracteres")
        String rua,

        @Schema(description = "Número do imóvel (máximo 20 caracteres)", example = "1000")
        @NotBlank(message = "O número não pode estar vazio")
        @Size(max = 20, message = "O número deve ter no máximo 20 caracteres")
        String numero,

        @Schema(description = "Nome da cidade (máximo 100 caracteres)", example = "São Paulo")
        @NotBlank(message = "A cidade não pode estar vazia")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @Schema(description = "CEP no formato 00000-000 ou 8 dígitos numéricos", example = "01310-100")
        @NotBlank(message = "O CEP não pode estar vazio")
        @Pattern(regexp = "\\d{5}-\\d{3}|\\d{8}", message = "CEP inválido")
        String cep
) {

}
