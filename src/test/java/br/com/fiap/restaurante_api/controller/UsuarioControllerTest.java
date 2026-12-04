package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import br.com.fiap.restaurante_api.dto.EnderecoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.handler.GlobalExceptionHandler;
import br.com.fiap.restaurante_api.service.UsuarioService;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
}
