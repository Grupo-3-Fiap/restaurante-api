package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import br.com.fiap.restaurante_api.dto.LoginRequestDTO;
import br.com.fiap.restaurante_api.dto.LoginResponseDTO;
import br.com.fiap.restaurante_api.dto.UsuarioLogadoDTO;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.exception.handler.GlobalExceptionHandler;
import br.com.fiap.restaurante_api.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(GlobalExceptionHandler.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void loginValidoRetorna200ComUsuarioSemSenha() throws Exception {
        UsuarioLogadoDTO usuarioLogado = new UsuarioLogadoDTO(
                1L,
                "Lucas Padilha",
                "lucas.padilha",
                TipoUsuario.CLIENTE
        );
        when(authService.autenticar(any(LoginRequestDTO.class)))
                .thenReturn(new LoginResponseDTO("Login válido", usuarioLogado));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "login": "lucas.padilha",
                                  "senha": "Senha@123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensagem").value("Login válido"))
                .andExpect(jsonPath("$.usuario.id").value(1))
                .andExpect(jsonPath("$.usuario.nome").value("Lucas Padilha"))
                .andExpect(jsonPath("$.usuario.login").value("lucas.padilha"))
                .andExpect(jsonPath("$.usuario.tipo").value("CLIENTE"))
                .andExpect(jsonPath("$.usuario.senha").doesNotExist())
                .andExpect(jsonPath("$.usuario.senha_hash").doesNotExist());
    }

    @Test
    void loginComCredenciaisInvalidasRetorna401ComProblemDetailCompleto() throws Exception {
        when(authService.autenticar(any(LoginRequestDTO.class)))
                .thenThrow(new CredenciaisInvalidasException("Login ou senha inválidos"));

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "login": "lucas.padilha",
                                  "senha": "senhaErrada"
                                }
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.type")
                        .value("https://api.restaurante.com/erros/credenciais-invalidas"))
                .andExpect(jsonPath("$.title").value("Credenciais inválidas"))
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.detail").value("Login ou senha inválidos"))
                .andExpect(jsonPath("$.instance").value("/api/v1/auth/login"));
    }

    @Test
    void loginComLoginEmBrancoRetorna400SemChamarServico() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "login": "   ",
                                  "senha": "Senha@123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }

    @Test
    void loginComSenhaEmBrancoRetorna400SemChamarServico() throws Exception {
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "login": "lucas.padilha",
                                  "senha": ""
                                }
                                """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(authService);
    }
}
