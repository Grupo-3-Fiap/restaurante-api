package br.com.fiap.restaurante_api.service;

import br.com.fiap.restaurante_api.dto.TrocaSenhaRequestDTO;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.domain.Usuario;
import br.com.fiap.restaurante_api.domain.TipoUsuario;
import br.com.fiap.restaurante_api.dto.EnderecoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.exception.UsuarioNaoEncontradoException;
import br.com.fiap.restaurante_api.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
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
import static org.mockito.Mockito.verifyNoMoreInteractions;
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
    void buscarPorNomeNuloRetornaTodosComDadosPublicos() {
        when(usuarioRepository.findAll()).thenReturn(List.of(usuarioPersistido(10L, "01310100")));

        var respostas = usuarioService.buscarPorNome(null);

        assertThat(respostas).hasSize(1);
        assertThat(respostas.getFirst().endereco().cep()).isEqualTo("01310-100");
        assertThat(respostas.getFirst().getClass().getRecordComponents())
                .extracting("name")
                .doesNotContain("senha");
        verify(usuarioRepository).findAll();
        verifyNoMoreInteractions(usuarioRepository);
    }

    @Test
    void buscarPorNomeEmBrancoRetornaTodos() {
        when(usuarioRepository.findAll()).thenReturn(List.of());

        assertThat(usuarioService.buscarPorNome("  ")).isEmpty();

        verify(usuarioRepository).findAll();
        verifyNoMoreInteractions(usuarioRepository);
    }

    @Test
    void buscarPorNomeParcialAplicaTrimEIgnoraCaseNoRepositorio() {
        when(usuarioRepository.findByNomeContainingIgnoreCase("Mar"))
                .thenReturn(List.of(usuarioPersistido(10L, "01310100")));

        var respostas = usuarioService.buscarPorNome("  Mar  ");

        assertThat(respostas).hasSize(1);
        assertThat(respostas.getFirst().endereco().cep()).isEqualTo("01310-100");
        verify(usuarioRepository).findByNomeContainingIgnoreCase("Mar");
        verifyNoMoreInteractions(usuarioRepository);
    }

    @Test
    void buscarPorNomeSemCorrespondenciasRetornaListaVazia() {
        when(usuarioRepository.findByNomeContainingIgnoreCase("zzz")).thenReturn(List.of());

        assertThat(usuarioService.buscarPorNome("zzz")).isEmpty();
    }

    @Test
    void buscarPorIdRetornaDtoSeguroComCepFormatado() {
        when(usuarioRepository.findById(10L))
                .thenReturn(Optional.of(usuarioPersistido(10L, "01310100")));

        var resposta = usuarioService.buscarPorId(10L);

        assertThat(resposta.id()).isEqualTo(10L);
        assertThat(resposta.endereco().cep()).isEqualTo("01310-100");
        assertThat(resposta.getClass().getRecordComponents())
                .extracting("name")
                .doesNotContain("senha");
    }

    @Test
    void buscarPorIdInexistenteLancaUsuarioNaoEncontrado() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.buscarPorId(99L))
                .isInstanceOf(UsuarioNaoEncontradoException.class)
                .hasMessage("Usuário não encontrado");
    }

    @Test
    void excluirRemoveUsuarioEncontrado() {
        Usuario usuario = usuarioPersistido(10L, "01310100");
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuario));

        usuarioService.excluir(10L);

        verify(usuarioRepository).delete(usuario);
    }

    @Test
    void excluirInexistenteLancaExcecaoSemChamarDelete() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.excluir(99L))
                .isInstanceOf(UsuarioNaoEncontradoException.class);

        verify(usuarioRepository, never()).delete(any(Usuario.class));
    }

    @Test
    void atualizarModificaDadosSemAlterarSenhaEFormataCep() {
        Usuario existente = usuarioPersistido(10L, "01310100");
        existente.setSenha("$2a$hash-original");
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByEmailAndIdNot("novo@email.com", 10L)).thenReturn(false);
        when(usuarioRepository.existsByLoginAndIdNot("Novo.Login", 10L)).thenReturn(false);
        when(usuarioRepository.saveAndFlush(existente)).thenAnswer(invocation -> {
            existente.setDataUltimaAlteracao(LocalDateTime.of(2026, 12, 4, 10, 30));
            return existente;
        });

        var resposta = usuarioService.atualizar(10L, atualizacao(
                "Novo Nome",
                " Novo@Email.com ",
                "  Novo.Login  ",
                TipoUsuario.DONO_RESTAURANTE,
                new EnderecoDTO("Rua Nova", "25", "Campinas", "13000-000")
        ));

        assertThat(existente.getNome()).isEqualTo("Novo Nome");
        assertThat(existente.getEmail()).isEqualTo("novo@email.com");
        assertThat(existente.getLogin()).isEqualTo("Novo.Login");
        assertThat(existente.getTipo()).isEqualTo(TipoUsuario.DONO_RESTAURANTE);
        assertThat(existente.getEndereco().getCep()).isEqualTo("13000000");
        assertThat(existente.getSenha()).isEqualTo("$2a$hash-original");
        assertThat(resposta.endereco().cep()).isEqualTo("13000-000");
        assertThat(resposta.dataUltimaAlteracao())
                .isEqualTo(LocalDateTime.of(2026, 12, 4, 10, 30));
        verify(usuarioRepository).existsByEmailAndIdNot("novo@email.com", 10L);
        verify(usuarioRepository).existsByLoginAndIdNot("Novo.Login", 10L);
        verify(usuarioRepository).saveAndFlush(existente);
    }

    @Test
    void atualizarComProprioEmailELoginNaoGeraConflito() {
        Usuario existente = usuarioPersistido(10L, "01310100");
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(usuarioRepository.existsByEmailAndIdNot("maria@email.com", 10L)).thenReturn(false);
        when(usuarioRepository.existsByLoginAndIdNot("maria.silva", 10L)).thenReturn(false);
        when(usuarioRepository.saveAndFlush(existente)).thenReturn(existente);

        usuarioService.atualizar(10L, atualizacao(
                existente.getNome(),
                existente.getEmail(),
                existente.getLogin(),
                existente.getTipo(),
                new EnderecoDTO("Av. Paulista", "1000", "São Paulo", "01310100")
        ));

        verify(usuarioRepository).saveAndFlush(existente);
    }

    @Test
    void atualizarComEmailDeOutroUsuarioLancaConflito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuarioPersistido(10L, "01310100")));
        when(usuarioRepository.existsByEmailAndIdNot("outro@email.com", 10L)).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.atualizar(10L, atualizacao(
                "Maria Silva",
                "outro@email.com",
                "maria.silva",
                TipoUsuario.CLIENTE,
                new EnderecoDTO("Rua", "1", "Cidade", "01310100")
        ))).isInstanceOf(EmailJaCadastradoException.class)
                .hasMessage("E-mail já cadastrado");

        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void atualizarComLoginDeOutroUsuarioLancaConflito() {
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(usuarioPersistido(10L, "01310100")));
        when(usuarioRepository.existsByEmailAndIdNot("maria@email.com", 10L)).thenReturn(false);
        when(usuarioRepository.existsByLoginAndIdNot("outro.login", 10L)).thenReturn(true);

        assertThatThrownBy(() -> usuarioService.atualizar(10L, atualizacao(
                "Maria Silva",
                "maria@email.com",
                "outro.login",
                TipoUsuario.CLIENTE,
                new EnderecoDTO("Rua", "1", "Cidade", "01310100")
        ))).isInstanceOf(LoginJaCadastradoException.class)
                .hasMessage("Login já cadastrado");

        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void atualizarUsuarioInexistenteLancaUsuarioNaoEncontrado() {
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.atualizar(999L, atualizacao(
                "Maria Silva",
                "maria@email.com",
                "maria.silva",
                TipoUsuario.CLIENTE,
                new EnderecoDTO("Rua", "1", "Cidade", "01310100")
        ))).isInstanceOf(UsuarioNaoEncontradoException.class);

        verify(usuarioRepository, never()).existsByEmailAndIdNot(any(), any());
        verify(usuarioRepository, never()).existsByLoginAndIdNot(any(), any());
        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void alterarSenhaComDadosValidosCodificaNovaSenhaESalva() {
        Usuario existente = usuarioPersistido(10L, "01310100");
        existente.setSenha("$2a$hash-antigo");
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(passwordEncoder.matches("SenhaAtual@123", "$2a$hash-antigo")).thenReturn(true);
        when(passwordEncoder.encode("NovaSenha@123")).thenReturn("$2a$hash-novo");

        usuarioService.alterarSenha(10L, new TrocaSenhaRequestDTO("SenhaAtual@123", "NovaSenha@123"));

        assertThat(existente.getSenha()).isEqualTo("$2a$hash-novo");
        verify(passwordEncoder).matches("SenhaAtual@123", "$2a$hash-antigo");
        verify(passwordEncoder).encode("NovaSenha@123");
        verify(usuarioRepository).saveAndFlush(existente);
    }

    @Test
    void alterarSenhaComSenhaAtualIncorretaLancaCredenciaisInvalidasSemPersistir() {
        Usuario existente = usuarioPersistido(10L, "01310100");
        existente.setSenha("$2a$hash-antigo");
        when(usuarioRepository.findById(10L)).thenReturn(Optional.of(existente));
        when(passwordEncoder.matches("SenhaErrada@123", "$2a$hash-antigo")).thenReturn(false);

        assertThatThrownBy(() -> usuarioService.alterarSenha(
                10L,
                new TrocaSenhaRequestDTO("SenhaErrada@123", "NovaSenha@123")
        ))
                .isInstanceOf(CredenciaisInvalidasException.class)
                .hasMessage("Senha atual incorreta");

        assertThat(existente.getSenha()).isEqualTo("$2a$hash-antigo");
        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
    }

    @Test
    void alterarSenhaDeUsuarioInexistenteLancaUsuarioNaoEncontradoSemPersistir() {
        when(usuarioRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> usuarioService.alterarSenha(
                999L,
                new TrocaSenhaRequestDTO("SenhaAtual@123", "NovaSenha@123")
        ))
                .isInstanceOf(UsuarioNaoEncontradoException.class)
                .hasMessage("Usuário não encontrado");

        verify(passwordEncoder, never()).matches(any(), any());
        verify(passwordEncoder, never()).encode(any());
        verify(usuarioRepository, never()).saveAndFlush(any(Usuario.class));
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

    private Usuario usuarioPersistido(Long id, String cep) {
        return Usuario.builder()
                .id(id)
                .nome("Maria Silva")
                .email("maria@email.com")
                .login("maria.silva")
                .senha("hash-que-nao-deve-ser-exposto")
                .tipo(TipoUsuario.CLIENTE)
                .endereco(br.com.fiap.restaurante_api.domain.Endereco.builder()
                        .rua("Av. Paulista")
                        .numero("1000")
                        .cidade("São Paulo")
                        .cep(cep)
                        .build())
                .dataUltimaAlteracao(LocalDateTime.of(2026, 12, 4, 10, 0))
                .build();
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

    private UsuarioAtualizacaoDTO atualizacao(
            String nome,
            String email,
            String login,
            TipoUsuario tipo,
            EnderecoDTO endereco
    ) {
        return new UsuarioAtualizacaoDTO(nome, email, login, tipo, endereco);
    }
}
