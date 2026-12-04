package br.com.fiap.restaurante_api.service;

import br.com.fiap.restaurante_api.domain.Usuario;
import br.com.fiap.restaurante_api.domain.TipoUsuario;
import br.com.fiap.restaurante_api.dto.EnderecoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.repository.UsuarioRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void cadastrarNormalizaCepArmazenaHashEDevolveDadosPublicos() {
        LocalDateTime alteracao = LocalDateTime.of(2026, 12, 2, 19, 0);
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(usuarioRepository.existsByLogin("maria.silva")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("hash-seguro");
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(42L);
            usuario.setDataUltimaAlteracao(alteracao);
            return usuario;
        });

        var resposta = usuarioService.cadastrar(request("01310-100"));

        ArgumentCaptor<Usuario> usuarioSalvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).saveAndFlush(usuarioSalvo.capture());
        assertThat(usuarioSalvo.getValue().getSenha()).isEqualTo("hash-seguro");
        assertThat(usuarioSalvo.getValue().getEndereco().getCep()).isEqualTo("01310100");
        assertThat(resposta.id()).isEqualTo(42L);
        assertThat(resposta.endereco().cep()).isEqualTo("01310-100");
        assertThat(resposta.dataUltimaAlteracao()).isEqualTo(alteracao);
    }

    @Test
    void normalizaLoginComTrimEPreservaMaiusculas() {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(usuarioRepository.existsByLogin("Maria.Silva")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("hash-seguro");
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(42L);
            usuario.setDataUltimaAlteracao(LocalDateTime.of(2026, 12, 2, 19, 0));
            return usuario;
        });

        usuarioService.cadastrar(request("01310100", "maria@email.com", "  Maria.Silva  "));

        ArgumentCaptor<Usuario> usuarioSalvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).saveAndFlush(usuarioSalvo.capture());
        verify(usuarioRepository).existsByLogin("Maria.Silva");
        assertThat(usuarioSalvo.getValue().getLogin()).isEqualTo("Maria.Silva");
    }

    @Test
    void normalizaEmailAntesDeVerificarEArmazenar() {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(usuarioRepository.existsByLogin("maria.silva")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("hash-seguro");
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(42L);
            usuario.setDataUltimaAlteracao(LocalDateTime.of(2026, 12, 2, 19, 0));
            return usuario;
        });

        usuarioService.cadastrar(request("01310100", "  Maria@Email.com "));

        ArgumentCaptor<Usuario> usuarioSalvo = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).saveAndFlush(usuarioSalvo.capture());
        assertThat(usuarioSalvo.getValue().getEmail()).isEqualTo("maria@email.com");
        verify(usuarioRepository).existsByEmail("maria@email.com");
    }

    @Test
    void cadastrarRejeitaEmailDuplicadoAntesDeVerificarLogin() {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.cadastrar(request("01310100")))
                .isInstanceOf(EmailJaCadastradoException.class)
                .hasMessage("E-mail já cadastrado");

        verify(usuarioRepository, never()).existsByLogin(any());
        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void cadastrarRejeitaLoginDuplicado() {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(usuarioRepository.existsByLogin("maria.silva")).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.cadastrar(request("01310100")))
                .isInstanceOf(LoginJaCadastradoException.class)
                .hasMessage("Login já cadastrado");

        verify(usuarioRepository, never()).saveAndFlush(any());
    }

    @Test
    void devolveCepNuloSemFalhar() {
        var resposta = cadastrarComCepPersistido(null);

        assertThat(resposta.endereco().cep()).isNull();
    }

    @Test
    void devolveCepDeTamanhoInvalidoSemFalhar() {
        var resposta = cadastrarComCepPersistido("1234567");

        assertThat(resposta.endereco().cep()).isEqualTo("1234567");
    }

    @Test
    void devolveCepComCaracteresNaoNumericosSemFalhar() {
        var resposta = cadastrarComCepPersistido("1234A678");

        assertThat(resposta.endereco().cep()).isEqualTo("1234A678");
    }

    private UsuarioResponseDTO cadastrarComCepPersistido(String cepPersistido) {
        when(usuarioRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(usuarioRepository.existsByLogin("maria.silva")).thenReturn(false);
        when(passwordEncoder.encode("Senha@123")).thenReturn("hash-seguro");
        when(usuarioRepository.saveAndFlush(any(Usuario.class))).thenAnswer(invocation -> {
            Usuario usuario = invocation.getArgument(0);
            usuario.setId(42L);
            usuario.setDataUltimaAlteracao(LocalDateTime.of(2026, 12, 2, 19, 0));
            usuario.getEndereco().setCep(cepPersistido);
            return usuario;
        });

        return usuarioService.cadastrar(request("01310100"));
    }

    private UsuarioRequestDTO request(String cep) {
        return request(cep, "maria@email.com", "maria.silva");
    }

    private UsuarioRequestDTO request(String cep, String email) {
        return request(cep, email, "maria.silva");
    }

    private UsuarioRequestDTO request(String cep, String email, String login) {
        return new UsuarioRequestDTO(
                "Maria Silva",
                email,
                login,
                "Senha@123",
                TipoUsuario.CLIENTE,
                new EnderecoDTO("Av. Paulista", "1000", "São Paulo", cep)
        );
    }
}
