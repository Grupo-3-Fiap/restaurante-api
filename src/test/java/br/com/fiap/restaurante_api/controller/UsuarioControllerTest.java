package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import br.com.fiap.restaurante_api.dto.EnderecoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.exception.UsuarioNaoEncontradoException;
import br.com.fiap.restaurante_api.exception.handler.GlobalExceptionHandler;
import br.com.fiap.restaurante_api.service.UsuarioService;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import br.com.fiap.restaurante_api.dto.TrocaSenhaRequestDTO;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;

import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UsuarioController.class)
@Import(GlobalExceptionHandler.class)
class UsuarioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsuarioService usuarioService;

    @Test
    void cadastrarRetorna201LocationEJsonSemSenha() throws Exception {
        when(usuarioService.cadastrar(any(UsuarioRequestDTO.class)))
                .thenReturn(response());

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/users/42"))
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.email").value("maria@email.com"))
                .andExpect(jsonPath("$.tipo").value("CLIENTE"))
                .andExpect(jsonPath("$.endereco.cep").value("01310-100"))
                .andExpect(jsonPath("$.dataUltimaAlteracao").exists())
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senha_hash").doesNotExist());

        verify(usuarioService).cadastrar(any(UsuarioRequestDTO.class));
    }

    @Test
    void enderecoNumeroMaiorQueColunaRetorna400SemChamarServico() throws Exception {
        String request = validRequest().replace("1000", "123456789012345678901");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void tipoEnumDesconhecidoRetorna400SemChamarServico() throws Exception {
        String request = validRequest().replace("\"CLIENTE\"", "\"ADMIN\"");

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(usuarioService);
    }

    @Test
    void emailDuplicadoRetorna409ComProblemDetailCompleto() throws Exception {
        when(usuarioService.cadastrar(any(UsuarioRequestDTO.class)))
                .thenThrow(new EmailJaCadastradoException("E-mail já cadastrado"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/email-ja-cadastrado"))
                .andExpect(jsonPath("$.title").value("E-mail já cadastrado"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("E-mail já cadastrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users"));
    }

    @Test
    void buscarPorNomeRetorna200ComListaSemSenhaECepFormatado() throws Exception {
        when(usuarioService.buscarPorNome("mar")).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/v1/users").param("nome", "mar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("Maria Silva"))
                .andExpect(jsonPath("$[0].endereco.cep").value("01310-100"))
                .andExpect(jsonPath("$[0].senha").doesNotExist())
                .andExpect(jsonPath("$[0].senha_hash").doesNotExist());
    }

    @Test
    void buscarSemParametroRetornaListaCompleta() throws Exception {
        when(usuarioService.buscarPorNome(null)).thenReturn(List.of(response()));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        verify(usuarioService).buscarPorNome(null);
    }

    @Test
    void buscarSemCorrespondenciasRetornaListaVazia() throws Exception {
        when(usuarioService.buscarPorNome("zzz")).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/users").param("nome", "zzz"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void buscarPorIdRetorna200ComUsuario() throws Exception {
        when(usuarioService.buscarPorId(42L)).thenReturn(response());

        mockMvc.perform(get("/api/v1/users/42"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42))
                .andExpect(jsonPath("$.endereco.cep").value("01310-100"))
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void buscarPorIdInexistenteRetorna404ComProblemDetailCompleto() throws Exception {
        when(usuarioService.buscarPorId(404L)).thenThrow(new UsuarioNaoEncontradoException());

        mockMvc.perform(get("/api/v1/users/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/usuario-nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/404"));
    }

    @Test
    void excluirRetorna204SemCorpo() throws Exception {
        doNothing().when(usuarioService).excluir(42L);

        mockMvc.perform(delete("/api/v1/users/42"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(usuarioService).excluir(42L);
    }

    @Test
    void excluirInexistenteRetorna404ComProblemDetailCompleto() throws Exception {
        org.mockito.Mockito.doThrow(new UsuarioNaoEncontradoException())
                .when(usuarioService).excluir(404L);

        mockMvc.perform(delete("/api/v1/users/404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/usuario-nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/404"));
    }

    @Test
    void atualizarRetorna200ComDadosAtualizadosSemSenha() throws Exception {
        when(usuarioService.atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateRequest()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Maria Silva"))
                .andExpect(jsonPath("$.endereco.cep").value("01310-100"))
                .andExpect(jsonPath("$.senha").doesNotExist())
                .andExpect(jsonPath("$.senha_hash").doesNotExist());
    }

    @Test
    void atualizarIgnoraCampoSenhaExtraNoJson() throws Exception {
        when(usuarioService.atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class)))
                .thenReturn(response());

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateRequest().replace(
                                "\"nome\": \"Maria Silva\",",
                                "\"nome\": \"Maria Silva\",\n  \"senha\": \"outra\","
                        )))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.senha").doesNotExist());
    }

    @Test
    void atualizarComCampoObrigatorioAusenteRetorna400SemChamarServico() throws Exception {
        String request = validUpdateRequest().replace("\"nome\": \"Maria Silva\",\n", "");

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class));
    }

    @Test
    void atualizarComCampoAcimaDoLimiteRetorna400SemChamarServico() throws Exception {
        String request = validUpdateRequest().replace(
                "\"nome\": \"Maria Silva\"",
                "\"nome\": \"" + "N".repeat(101) + "\""
        );

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class));
    }

    @Test
    void atualizarComNomeMenorQueMinimoRetorna400SemChamarServico() throws Exception {
        String request = validUpdateRequest().replace(
                "\"nome\": \"Maria Silva\"",
                "\"nome\": \"A\""
        );

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class));
    }

    @Test
    void atualizarComLoginMenorQueMinimoRetorna400SemChamarServico() throws Exception {
        String request = validUpdateRequest().replace(
                "\"login\": \"maria.silva\"",
                "\"login\": \"ab\""
        );

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class));
    }

    @Test
    void atualizarUsuarioInexistenteRetorna404ComProblemDetailCompleto() throws Exception {
        when(usuarioService.atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class)))
                .thenThrow(new UsuarioNaoEncontradoException());

        mockMvc.perform(put("/api/v1/users/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateRequest()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/usuario-nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/999"));
    }

    @Test
    void atualizarEmailDuplicadoRetorna409Completo() throws Exception {
        when(usuarioService.atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class)))
                .thenThrow(new EmailJaCadastradoException("E-mail já cadastrado"));

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateRequest()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/email-ja-cadastrado"))
                .andExpect(jsonPath("$.title").value("E-mail já cadastrado"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("E-mail já cadastrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/42"));
    }

    @Test
    void atualizarLoginDuplicadoRetorna409Completo() throws Exception {
        when(usuarioService.atualizar(any(Long.class), any(UsuarioAtualizacaoDTO.class)))
                .thenThrow(new LoginJaCadastradoException("Login já cadastrado"));

        mockMvc.perform(put("/api/v1/users/42")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validUpdateRequest()))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/login-ja-cadastrado"))
                .andExpect(jsonPath("$.title").value("Login já cadastrado"))
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.detail").value("Login já cadastrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/42"));
    }

    @Test
    void alterarSenhaRetorna204SemCorpo() throws Exception {
        doNothing().when(usuarioService).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));

        mockMvc.perform(patch("/api/v1/users/42/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaAtual": "SenhaAtual@123",
                                  "novaSenha": "NovaSenha@123"
                                }
                                """))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(usuarioService).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));
    }

    @Test
    void alterarSenhaComNovaSenhaMenorQueMinimoRetorna400SemChamarServico() throws Exception {
        mockMvc.perform(patch("/api/v1/users/42/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaAtual": "SenhaAtual@123",
                                  "novaSenha": "1234567"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));
    }

    @Test
    void alterarSenhaComNovaSenhaMaiorQueMaximoRetorna400SemChamarServico() throws Exception {
        mockMvc.perform(patch("/api/v1/users/42/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaAtual": "SenhaAtual@123",
                                  "novaSenha": "%s"
                                }
                                """.formatted("S".repeat(61))))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));
    }

    @Test
    void alterarSenhaComCamposEmBrancoRetorna400SemChamarServico() throws Exception {
        mockMvc.perform(patch("/api/v1/users/42/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaAtual": "   ",
                                  "novaSenha": "   "
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(usuarioService, never()).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));
    }

    @Test
    void alterarSenhaComSenhaAtualIncorretaRetorna401ComProblemDetailCompleto() throws Exception {
        doThrow(new CredenciaisInvalidasException("Senha atual incorreta"))
                .when(usuarioService).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));

        mockMvc.perform(patch("/api/v1/users/42/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaAtual": "SenhaErrada@123",
                                  "novaSenha": "NovaSenha@123"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/credenciais-invalidas"))
                .andExpect(jsonPath("$.title").value("Credenciais inválidas"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Senha atual incorreta"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/42/password"));
    }

    @Test
    void alterarSenhaDeUsuarioInexistenteRetorna404ComProblemDetailCompleto() throws Exception {
        doThrow(new UsuarioNaoEncontradoException())
                .when(usuarioService).alterarSenha(any(Long.class), any(TrocaSenhaRequestDTO.class));

        mockMvc.perform(patch("/api/v1/users/999/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "senhaAtual": "SenhaAtual@123",
                                  "novaSenha": "NovaSenha@123"
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/usuario-nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Usuário não encontrado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/999/password"));
    }

    @Test
    void cadastrarComCamposInvalidosRetorna400ComListaErrors() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "   ",
                                  "email": "email-invalido",
                                  "login": "maria.silva",
                                  "senha": "Senha@123",
                                  "tipo": "CLIENTE",
                                  "endereco": {
                                    "rua": "Av. Paulista",
                                    "numero": "1000",
                                    "cidade": "São Paulo",
                                    "cep": "01310100"
                                  }
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/dados-invalidos"))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/v1/users"))
                .andExpect(jsonPath("$.errors.length()").value(2))
                .andExpect(jsonPath("$.errors[*].campo", org.hamcrest.Matchers.containsInAnyOrder("nome", "email")));
    }

    @Test
    void cadastrarComTipoEnumInvalidoRetorna400ProblemDetailCompleto() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validRequest().replace("\"CLIENTE\"", "\"ADMIN\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/dados-invalidos"))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value(org.hamcrest.Matchers.containsString("ADMIN")))
                .andExpect(jsonPath("$.instance").value("/api/v1/users"));
    }

    @Test
    void cadastrarComJsonMalformadoRetorna400ProblemDetailCompleto() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Maria Silva",
                                  "email": "maria@email.com"
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/dados-invalidos"))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/v1/users"));
    }

    @Test
    void erroInesperadoRetorna500SemVazarStacktrace() throws Exception {
        when(usuarioService.buscarPorId(10L)).thenThrow(new RuntimeException("Falha interna no pool JDBC"));

        mockMvc.perform(get("/api/v1/users/10"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/erro-interno"))
                .andExpect(jsonPath("$.title").value("Erro interno"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.detail").value("Ocorreu um erro interno inesperado"))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/10"))
                .andExpect(jsonPath("$.trace").doesNotExist());
    }

    @Test
    void buscarPorIdComTipoInvalidoRetorna400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/users/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/dados-invalidos"))
                .andExpect(jsonPath("$.title").value("Dados inválidos"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.instance").value("/api/v1/users/abc"));
    }

    @Test
    void rotaInexistenteRetorna404ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/nao-existe"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/recurso-nao-encontrado"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.instance").value("/api/v1/nao-existe"));
    }

    @Test
    void metodoNaoSuportadoRetorna405ProblemDetail() throws Exception {
        mockMvc.perform(delete("/api/v1/users"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.type").value("https://api.restaurante.com/erros/metodo-nao-permitido"))
                .andExpect(jsonPath("$.title").value("Método não permitido"))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.instance").value("/api/v1/users"));
    }

    private UsuarioResponseDTO response() {
        return new UsuarioResponseDTO(
                42L,
                "Maria Silva",
                "maria@email.com",
                "maria.silva",
                TipoUsuario.CLIENTE,
                new EnderecoDTO("Av. Paulista", "1000", "São Paulo", "01310-100"),
                LocalDateTime.of(2026, 12, 4, 9, 0)
        );
    }

    private String validRequest() {
        return """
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
    }

    private String validUpdateRequest() {
        return """
                {
                  "nome": "Maria Silva",
                  "email": "maria@email.com",
                  "login": "maria.silva",
                  "tipo": "CLIENTE",
                  "endereco": {
                    "rua": "Av. Paulista",
                    "numero": "1000",
                    "cidade": "São Paulo",
                    "cep": "01310-100"
                  }
                }
                """;
    }
}
