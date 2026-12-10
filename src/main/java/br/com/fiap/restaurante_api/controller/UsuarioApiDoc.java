package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.ResponseEntity;

/**
 * Contrato de documentação OpenAPI / Swagger dos endpoints de usuários.
 */
@Tag(
        name = "Usuários",
        description = "Operações de cadastro, consulta, atualização e exclusão de usuários"
)
public interface UsuarioApiDoc {

    @Operation(
            summary = "Buscar usuários por nome",
            description = "Busca usuários por trecho parcial do nome, sem diferenciar maiúsculas e minúsculas. "
                    + "Quando o parâmetro 'nome' não é informado, retorna todos os usuários cadastrados."
    )
    ResponseEntity<List<UsuarioResponseDTO>> buscarPorNome(String nome);

    @Operation(
            summary = "Buscar usuário por ID",
            description = "Consulta os dados de um usuário específico a partir do seu identificador."
    )
    ResponseEntity<UsuarioResponseDTO> buscarPorId(Long id);

    @Operation(
            summary = "Excluir usuário",
            description = "Remove permanentemente um usuário cadastrado a partir do seu identificador."
    )
    ResponseEntity<Void> excluir(Long id);

    @Operation(
            summary = "Atualizar dados do usuário",
            description = "Atualiza os dados cadastrais e o endereço de um usuário existente, exceto a senha."
    )
    ResponseEntity<UsuarioResponseDTO> atualizar(Long id, UsuarioAtualizacaoDTO dto);

    @Operation(
            summary = "Cadastrar usuário",
            description = "Cadastra um novo usuário com perfil de Dono de restaurante (DONO_RESTAURANTE) ou Cliente (CLIENTE)."
    )
    ResponseEntity<UsuarioResponseDTO> cadastrar(UsuarioRequestDTO usuarioRequestDTO);
}
