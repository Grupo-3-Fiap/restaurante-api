package br.com.fiap.restaurante_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;


public record EnderecoDTO(

        @NotBlank(message = "O nome da rua não pode estar vazio")
        String rua,

        @NotBlank(message = "O número não pode estar vazio")
        String numero,

        @NotBlank(message = "A cidade não pode estar vazio")
        String cidade,

        @NotBlank(message = "O CEP não pode estar vazio")
        @Pattern(regexp = "\\d{5}-\\d{3}|\\d{8}", message = "CEP inválido")
        String cep
) {

}
