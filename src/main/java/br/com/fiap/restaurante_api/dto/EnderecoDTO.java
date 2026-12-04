package br.com.fiap.restaurante_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;


public record EnderecoDTO(

        @NotBlank(message = "O nome da rua não pode estar vazio")
        @Size(max = 150, message = "A rua deve ter no máximo 150 caracteres")
        String rua,

        @NotBlank(message = "O número não pode estar vazio")
        @Size(max = 20, message = "O número deve ter no máximo 20 caracteres")
        String numero,

        @NotBlank(message = "A cidade não pode estar vazia")
        @Size(max = 100, message = "A cidade deve ter no máximo 100 caracteres")
        String cidade,

        @NotBlank(message = "O CEP não pode estar vazio")
        @Pattern(regexp = "\\d{5}-\\d{3}|\\d{8}", message = "CEP inválido")
        String cep
) {

}
