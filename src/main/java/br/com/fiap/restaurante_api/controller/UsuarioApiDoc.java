package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.dto.TrocaSenhaRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

/**
 * Contrato de documentação OpenAPI / Swagger dos endpoints de usuários.
 */
@Tag(
        name = "Usuários",
        description = "Operações de cadastro, consulta, atualização, troca de senha e exclusão de usuários"
)
public interface UsuarioApiDoc {

    String EXEMPLO_REQUEST_CADASTRO = """
            {
              "nome": "Maria Silva",
              "email": "maria@email.com",
              "login": "maria.silva",
              "senha": "Senha@123",
              "tipo": "CLIENTE",
              "endereco": {
                "rua": "Av. Paulista",
                "numero": "1000",
                "cidade": "São Paulo",
                "cep": "01310-100"
              }
            }
            """;

    String EXEMPLO_RESPONSE_USUARIO = """
            {
              "id": 1,
              "nome": "Maria Silva",
              "email": "maria@email.com",
              "login": "maria.silva",
              "tipo": "CLIENTE",
              "endereco": {
                "rua": "Av. Paulista",
                "numero": "1000",
                "cidade": "São Paulo",
                "cep": "01310-100"
              },
              "dataUltimaAlteracao": "2026-04-15T14:30:00"
            }
            """;

    String EXEMPLO_RESPONSE_LISTA_USUARIOS = """
            [
              {
                "id": 1,
                "nome": "Maria Silva",
                "email": "maria@email.com",
                "login": "maria.silva",
                "tipo": "CLIENTE",
                "endereco": {
                  "rua": "Av. Paulista",
                  "numero": "1000",
                  "cidade": "São Paulo",
                  "cep": "01310-100"
                },
                "dataUltimaAlteracao": "2026-04-15T14:30:00"
              }
            ]
            """;

    String EXEMPLO_REQUEST_ATUALIZACAO = """
            {
              "nome": "Maria Oliveira",
              "email": "maria.oliveira@email.com",
              "login": "maria.oliveira",
              "tipo": "DONO_RESTAURANTE",
              "endereco": {
                "rua": "Rua Augusta",
                "numero": "500",
                "cidade": "São Paulo",
                "cep": "01304-000"
              }
            }
            """;

    String EXEMPLO_RESPONSE_USUARIO_ATUALIZADO = """
            {
              "id": 1,
              "nome": "Maria Oliveira",
              "email": "maria.oliveira@email.com",
              "login": "maria.oliveira",
              "tipo": "DONO_RESTAURANTE",
              "endereco": {
                "rua": "Rua Augusta",
                "numero": "500",
                "cidade": "São Paulo",
                "cep": "01304-000"
              },
              "dataUltimaAlteracao": "2026-04-15T15:10:00"
            }
            """;

    String EXEMPLO_REQUEST_TROCA_SENHA = """
            {
              "senhaAtual": "Senha@123",
              "novaSenha": "NovaSenha@456"
            }
            """;

    String EXEMPLO_ERRO_400_CADASTRO = """
            {
              "type": "https://api.restaurante.com/erros/dados-invalidos",
              "title": "Dados inválidos",
              "status": 400,
              "detail": "Um ou mais campos estão inválidos",
              "instance": "/api/v1/users",
              "errors": [
                {
                  "campo": "email",
                  "mensagem": "O formato do e-mail é inválido"
                },
                {
                  "campo": "senha",
                  "mensagem": "A senha deve ter entre 8 e 60 caracteres"
                }
              ]
            }
            """;

    String EXEMPLO_ERRO_400_ATUALIZACAO = """
            {
              "type": "https://api.restaurante.com/erros/dados-invalidos",
              "title": "Dados inválidos",
              "status": 400,
              "detail": "Um ou mais campos estão inválidos",
              "instance": "/api/v1/users/1",
              "errors": [
                {
                  "campo": "endereco.cep",
                  "mensagem": "CEP inválido"
                }
              ]
            }
            """;

    String EXEMPLO_ERRO_400_SENHA = """
            {
              "type": "https://api.restaurante.com/erros/dados-invalidos",
              "title": "Dados inválidos",
              "status": 400,
              "detail": "Um ou mais campos estão inválidos",
              "instance": "/api/v1/users/1/password",
              "errors": [
                {
                  "campo": "novaSenha",
                  "mensagem": "A nova senha deve ter entre 8 e 60 caracteres"
                }
              ]
            }
            """;

    String EXEMPLO_ERRO_401_SENHA = """
            {
              "type": "https://api.restaurante.com/erros/credenciais-invalidas",
              "title": "Credenciais inválidas",
              "status": 401,
              "detail": "Senha atual incorreta",
              "instance": "/api/v1/users/1/password"
            }
            """;

    String EXEMPLO_ERRO_404_USUARIO = """
            {
              "type": "https://api.restaurante.com/erros/usuario-nao-encontrado",
              "title": "Usuário não encontrado",
              "status": 404,
              "detail": "Usuário não encontrado",
              "instance": "/api/v1/users/999"
            }
            """;

    String EXEMPLO_ERRO_404_SENHA = """
            {
              "type": "https://api.restaurante.com/erros/usuario-nao-encontrado",
              "title": "Usuário não encontrado",
              "status": 404,
              "detail": "Usuário não encontrado",
              "instance": "/api/v1/users/999/password"
            }
            """;

    String EXEMPLO_ERRO_409_EMAIL_POST = """
            {
              "type": "https://api.restaurante.com/erros/email-ja-cadastrado",
              "title": "E-mail já cadastrado",
              "status": 409,
              "detail": "E-mail já cadastrado",
              "instance": "/api/v1/users"
            }
            """;

    String EXEMPLO_ERRO_409_LOGIN_POST = """
            {
              "type": "https://api.restaurante.com/erros/login-ja-cadastrado",
              "title": "Login já cadastrado",
              "status": 409,
              "detail": "Login já cadastrado",
              "instance": "/api/v1/users"
            }
            """;

    String EXEMPLO_ERRO_409_EMAIL_PUT = """
            {
              "type": "https://api.restaurante.com/erros/email-ja-cadastrado",
              "title": "E-mail já cadastrado",
              "status": 409,
              "detail": "E-mail já cadastrado",
              "instance": "/api/v1/users/1"
            }
            """;

    String EXEMPLO_ERRO_409_LOGIN_PUT = """
            {
              "type": "https://api.restaurante.com/erros/login-ja-cadastrado",
              "title": "Login já cadastrado",
              "status": 409,
              "detail": "Login já cadastrado",
              "instance": "/api/v1/users/1"
            }
            """;

    @Operation(
            summary = "Buscar usuários por nome",
            description = "Busca usuários por trecho parcial do nome, sem diferenciar maiúsculas e minúsculas. "
                    + "Quando o parâmetro 'nome' não é informado, retorna todos os usuários cadastrados."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Lista de usuários encontrados (retorna lista vazia quando não há correspondências)",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            array = @ArraySchema(schema = @Schema(implementation = UsuarioResponseDTO.class)),
                            examples = @ExampleObject(
                                    name = "listaUsuarios",
                                    summary = "Usuários retornados na busca",
                                    value = EXEMPLO_RESPONSE_LISTA_USUARIOS
                            )
                    )
            )
    })
    ResponseEntity<List<UsuarioResponseDTO>> buscarPorNome(
            @Parameter(
                    description = "Trecho parcial do nome para filtro sem diferenciar maiúsculas e minúsculas (opcional)",
                    example = "Maria"
            )
            String nome
    );

    @Operation(
            summary = "Buscar usuário por ID",
            description = "Consulta os dados cadastrais de um usuário específico a partir do seu identificador único."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Usuário encontrado com sucesso",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UsuarioResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "usuarioEncontrado",
                                    summary = "Dados públicos do usuário",
                                    value = EXEMPLO_RESPONSE_USUARIO
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado para o ID informado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "usuarioNaoEncontrado",
                                    summary = "Usuário inexistente",
                                    value = EXEMPLO_ERRO_404_USUARIO
                            )
                    )
            )
    })
    ResponseEntity<UsuarioResponseDTO> buscarPorId(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "1",
                    required = true
            )
            Long id
    );

    @Operation(
            summary = "Excluir usuário",
            description = "Remove permanentemente um usuário cadastrado a partir do seu identificador único."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Usuário excluído com sucesso (sem corpo na resposta)",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado para o ID informado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "usuarioNaoEncontrado",
                                    summary = "Usuário inexistente",
                                    value = EXEMPLO_ERRO_404_USUARIO
                            )
                    )
            )
    })
    ResponseEntity<Void> excluir(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "1",
                    required = true
            )
            Long id
    );

    @Operation(
            summary = "Atualizar dados do usuário",
            description = "Atualiza os dados cadastrais e o endereço de um usuário existente, exceto a senha "
                    + "(que possui endpoint dedicado em PATCH /api/v1/users/{id}/password).",
            requestBody = @RequestBody(
                    description = "Novos dados cadastrais e endereço do usuário (sem o campo senha)",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UsuarioAtualizacaoDTO.class),
                            examples = @ExampleObject(
                                    name = "atualizacaoUsuario",
                                    summary = "Atualização cadastral completa",
                                    value = EXEMPLO_REQUEST_ATUALIZACAO
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Dados do usuário atualizados com sucesso",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UsuarioResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "usuarioAtualizado",
                                    summary = "Usuário após atualização",
                                    value = EXEMPLO_RESPONSE_USUARIO_ATUALIZADO
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição de atualização",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "dadosInvalidosAtualizacao",
                                    summary = "Erro de validação nos campos enviados",
                                    value = EXEMPLO_ERRO_400_ATUALIZACAO
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado para o ID informado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "usuarioNaoEncontrado",
                                    summary = "Usuário inexistente",
                                    value = EXEMPLO_ERRO_404_USUARIO
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "E-mail ou login já utilizado por outro usuário cadastrado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = {
                                    @ExampleObject(
                                            name = "emailJaCadastrado",
                                            summary = "E-mail já cadastrado",
                                            value = EXEMPLO_ERRO_409_EMAIL_PUT
                                    ),
                                    @ExampleObject(
                                            name = "loginJaCadastrado",
                                            summary = "Login já cadastrado",
                                            value = EXEMPLO_ERRO_409_LOGIN_PUT
                                    )
                            }
                    )
            )
    })
    ResponseEntity<UsuarioResponseDTO> atualizar(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "1",
                    required = true
            )
            Long id,
            UsuarioAtualizacaoDTO dto
    );

    @Operation(
            summary = "Cadastrar usuário",
            description = "Cadastra um novo usuário com perfil de Dono de restaurante (DONO_RESTAURANTE) "
                    + "ou Cliente (CLIENTE). Retorna HTTP 201 com cabeçalho Location e sem expor a senha.",
            requestBody = @RequestBody(
                    description = "Dados obrigatórios para cadastro de um novo usuário",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UsuarioRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "cadastroCliente",
                                    summary = "Cadastro de usuário cliente",
                                    value = EXEMPLO_REQUEST_CADASTRO
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuário cadastrado com sucesso",
                    headers = @Header(
                            name = "Location",
                            description = "URI do usuário recém-cadastrado",
                            schema = @Schema(type = "string", example = "/api/v1/users/1")
                    ),
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = UsuarioResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "usuarioCadastrado",
                                    summary = "Usuário criado sem expor a senha",
                                    value = EXEMPLO_RESPONSE_USUARIO
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos na requisição de cadastro",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "dadosInvalidosCadastro",
                                    summary = "Erro de validação nos campos enviados",
                                    value = EXEMPLO_ERRO_400_CADASTRO
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "E-mail ou login já cadastrado na base",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = {
                                    @ExampleObject(
                                            name = "emailJaCadastrado",
                                            summary = "E-mail já cadastrado",
                                            value = EXEMPLO_ERRO_409_EMAIL_POST
                                    ),
                                    @ExampleObject(
                                            name = "loginJaCadastrado",
                                            summary = "Login já cadastrado",
                                            value = EXEMPLO_ERRO_409_LOGIN_POST
                                    )
                            }
                    )
            )
    })
    ResponseEntity<UsuarioResponseDTO> cadastrar(UsuarioRequestDTO usuarioRequestDTO);

    @Operation(
            summary = "Alterar senha do usuário",
            description = "Realiza a troca exclusiva da senha de um usuário mediante validação da senha atual.",
            requestBody = @RequestBody(
                    description = "Senha atual cadastrada e nova senha desejada",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = TrocaSenhaRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "trocaSenha",
                                    summary = "Solicitação de troca de senha",
                                    value = EXEMPLO_REQUEST_TROCA_SENHA
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Senha alterada com sucesso (sem corpo na resposta)",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos para troca de senha",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "dadosInvalidosSenha",
                                    summary = "Nova senha fora das regras de validação",
                                    value = EXEMPLO_ERRO_400_SENHA
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Senha atual incorreta",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "senhaAtualIncorreta",
                                    summary = "Senha atual não confere",
                                    value = EXEMPLO_ERRO_401_SENHA
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuário não encontrado para o ID informado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "usuarioNaoEncontrado",
                                    summary = "Usuário inexistente",
                                    value = EXEMPLO_ERRO_404_SENHA
                            )
                    )
            )
    })
    ResponseEntity<Void> alterarSenha(
            @Parameter(
                    description = "Identificador único do usuário",
                    example = "1",
                    required = true
            )
            Long id,
            TrocaSenhaRequestDTO dto
    );
}
