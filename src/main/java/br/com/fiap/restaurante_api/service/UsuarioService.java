package br.com.fiap.restaurante_api.service;

import br.com.fiap.restaurante_api.domain.Endereco;
import br.com.fiap.restaurante_api.domain.Usuario;
import br.com.fiap.restaurante_api.dto.EnderecoDTO;
import br.com.fiap.restaurante_api.dto.TrocaSenhaRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.exception.UsuarioNaoEncontradoException;
import br.com.fiap.restaurante_api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void alterarSenha(Long id, TrocaSenhaRequestDTO dto) {
        Usuario usuario = buscarEntidadePorId(id);

        if (!passwordEncoder.matches(dto.senhaAtual(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException("Senha atual incorreta");
        }

        usuario.setSenha(passwordEncoder.encode(dto.novaSenha()));
        usuarioRepository.saveAndFlush(usuario);
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        String emailNormalizado = dto.email().trim().toLowerCase(Locale.ROOT);
        String loginNormalizado = dto.login().trim();
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }
        if (usuarioRepository.existsByLogin(loginNormalizado)) {
            throw new LoginJaCadastradoException("Login já cadastrado");
        }

        EnderecoDTO enderecoDTO = dto.endereco();
        Endereco endereco = Endereco.builder()
                .rua(enderecoDTO.rua())
                .numero(enderecoDTO.numero())
                .cidade(enderecoDTO.cidade())
                .cep(enderecoDTO.cep().replace("-", ""))
                .build();

        Usuario usuario = Usuario.builder()
                .nome(dto.nome())
                .email(emailNormalizado)
                .login(loginNormalizado)
                .senha(passwordEncoder.encode(dto.senha()))
                .tipo(dto.tipo())
                .endereco(endereco)
                .build();

        Usuario salvo = usuarioRepository.saveAndFlush(usuario);
        return toResponseDTO(salvo);
    }

    @Transactional
    public UsuarioResponseDTO atualizar(Long id, UsuarioAtualizacaoDTO dto) {
        Usuario usuario = buscarEntidadePorId(id);
        String emailNormalizado = dto.email().trim().toLowerCase(Locale.ROOT);
        String loginNormalizado = dto.login().trim();

        if (usuarioRepository.existsByEmailAndIdNot(emailNormalizado, id)) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }
        if (usuarioRepository.existsByLoginAndIdNot(loginNormalizado, id)) {
            throw new LoginJaCadastradoException("Login já cadastrado");
        }

        EnderecoDTO enderecoDTO = dto.endereco();
        usuario.setNome(dto.nome());
        usuario.setEmail(emailNormalizado);
        usuario.setLogin(loginNormalizado);
        usuario.setTipo(dto.tipo());
        usuario.setEndereco(Endereco.builder()
                .rua(enderecoDTO.rua())
                .numero(enderecoDTO.numero())
                .cidade(enderecoDTO.cidade())
                .cep(enderecoDTO.cep().replace("-", ""))
                .build());

        return toResponseDTO(usuarioRepository.saveAndFlush(usuario));
    }

    @Transactional(readOnly = true)
    public List<UsuarioResponseDTO> buscarPorNome(String nome) {
        List<Usuario> usuarios = nome == null || nome.isBlank()
                ? usuarioRepository.findAll()
                : usuarioRepository.findByNomeContainingIgnoreCase(nome.trim());
        return usuarios.stream().map(this::toResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public UsuarioResponseDTO buscarPorId(Long id) {
        return toResponseDTO(buscarEntidadePorId(id));
    }

    public Usuario buscarEntidadePorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(UsuarioNaoEncontradoException::new);
    }

    @Transactional
    public void excluir(Long id) {
        Usuario usuario = buscarEntidadePorId(id);
        usuarioRepository.delete(usuario);
    }

    private UsuarioResponseDTO toResponseDTO(Usuario usuario) {
        Endereco endereco = usuario.getEndereco();
        return new UsuarioResponseDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                usuario.getLogin(),
                usuario.getTipo(),
                new EnderecoDTO(
                        endereco.getRua(),
                        endereco.getNumero(),
                        endereco.getCidade(),
                        formatarCep(endereco.getCep())
                ),
                usuario.getDataUltimaAlteracao()
        );
    }

    private String formatarCep(String cep) {
        if (cep != null && cep.matches("\\d{8}")) {
            return cep.substring(0, 5) + "-" + cep.substring(5);
        }
        return cep;
    }
}
