package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.dto.LoginRequestDTO;
import br.com.fiap.restaurante_api.dto.LoginResponseDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

/**
 * Contrato de documentação OpenAPI / Swagger dos endpoints de autenticação.
 */
@Tag(
        name = "Autenticação",
        description = "Operações de validação de credenciais e autenticação de usuários"
)
public interface AuthApiDoc {

    String EXEMPLO_REQUEST_LOGIN = """
            {
              "login": "maria.silva",
              "senha": "Senha@123"
            }
            """;

    String EXEMPLO_RESPONSE_LOGIN = """
            {
              "mensagem": "Login válido",
              "usuario": {
                "id": 1,
                "nome": "Maria Silva",
                "login": "maria.silva",
                "tipo": "CLIENTE"
              }
            }
            """;

    String EXEMPLO_ERRO_400_LOGIN = """
            {
              "type": "https://api.restaurante.com/erros/dados-invalidos",
              "title": "Dados inválidos",
              "status": 400,
              "detail": "Um ou mais campos estão inválidos",
              "instance": "/api/v1/auth/login",
              "errors": [
                {
                  "campo": "login",
                  "mensagem": "O login é obrigatório"
                },
                {
                  "campo": "senha",
                  "mensagem": "A senha é obrigatória"
                }
              ]
            }
            """;

    String EXEMPLO_ERRO_401_LOGIN = """
            {
              "type": "https://api.restaurante.com/erros/credenciais-invalidas",
              "title": "Credenciais inválidas",
              "status": 401,
              "detail": "Login ou senha inválidos",
              "instance": "/api/v1/auth/login"
            }
            """;

    @Operation(
            summary = "Validar login e senha",
            description = "Valida as credenciais informadas (login e senha) contra o cadastro persistido "
                    + "e retorna a confirmação de autenticação com o resumo do usuário.",
            requestBody = @RequestBody(
                    description = "Credenciais de acesso (login e senha)",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = LoginRequestDTO.class),
                            examples = @ExampleObject(
                                    name = "credenciaisLogin",
                                    summary = "Credenciais válidas de login",
                                    value = EXEMPLO_REQUEST_LOGIN
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Credenciais válidas",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = LoginResponseDTO.class),
                            examples = @ExampleObject(
                                    name = "loginValido",
                                    summary = "Autenticação realizada com sucesso",
                                    value = EXEMPLO_RESPONSE_LOGIN
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados de login inválidos ou campos obrigatórios em branco",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "dadosInvalidosLogin",
                                    summary = "Erro de validação nos campos enviados",
                                    value = EXEMPLO_ERRO_400_LOGIN
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "Login ou senha inválidos",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_PROBLEM_JSON_VALUE,
                            schema = @Schema(implementation = ProblemDetail.class),
                            examples = @ExampleObject(
                                    name = "credenciaisInvalidas",
                                    summary = "Credenciais incorretas",
                                    value = EXEMPLO_ERRO_401_LOGIN
                            )
                    )
            )
    })
    ResponseEntity<LoginResponseDTO> login(LoginRequestDTO dto);
}
