package br.com.fiap.restaurante_api.service;

import br.com.fiap.restaurante_api.domain.TipoUsuario;
import br.com.fiap.restaurante_api.domain.Usuario;
import br.com.fiap.restaurante_api.dto.LoginRequestDTO;
import br.com.fiap.restaurante_api.dto.LoginResponseDTO;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void autenticarComCredenciaisValidasAplicaTrimERetornaUsuarioSemSenha() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setNome("Lucas Padilha");
        usuario.setLogin("lucas.padilha");
        usuario.setSenha("$2a$10$hashSalvoNoBanco");
        usuario.setTipo(TipoUsuario.CLIENTE);

        when(usuarioRepository.findByLogin("lucas.padilha")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("Senha@123", "$2a$10$hashSalvoNoBanco")).thenReturn(true);

        LoginResponseDTO response = authService.autenticar(
                new LoginRequestDTO("  lucas.padilha  ", "Senha@123")
        );

        assertThat(response.mensagem()).isEqualTo("Login válido");
        assertThat(response.usuario().id()).isEqualTo(1L);
        assertThat(response.usuario().nome()).isEqualTo("Lucas Padilha");
        assertThat(response.usuario().login()).isEqualTo("lucas.padilha");
        assertThat(response.usuario().tipo()).isEqualTo(TipoUsuario.CLIENTE);
        verify(usuarioRepository).findByLogin("lucas.padilha");
    }

    @Test
    void autenticarComLoginInexistenteLancaCredenciaisInvalidasException() {
        when(usuarioRepository.findByLogin("nao.existe")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.autenticar(new LoginRequestDTO("nao.existe", "Senha@123")))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Login ou senha inválidos");

        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void autenticarComSenhaIncorretaLancaCredenciaisInvalidasException() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setLogin("lucas.padilha");
        usuario.setSenha("$2a$10$hashSalvoNoBanco");

        when(usuarioRepository.findByLogin("lucas.padilha")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("senhaErrada", "$2a$10$hashSalvoNoBanco")).thenReturn(false);

        assertThatThrownBy(() -> authService.autenticar(new LoginRequestDTO("lucas.padilha", "senhaErrada")))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Login ou senha inválidos");
    }
}