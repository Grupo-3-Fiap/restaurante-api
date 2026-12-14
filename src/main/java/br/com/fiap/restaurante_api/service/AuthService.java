package br.com.fiap.restaurante_api.service;

import br.com.fiap.restaurante_api.domain.Usuario;
import br.com.fiap.restaurante_api.dto.LoginRequestDTO;
import br.com.fiap.restaurante_api.dto.LoginResponseDTO;
import br.com.fiap.restaurante_api.dto.UsuarioLogadoDTO;
import br.com.fiap.restaurante_api.exception.CredenciaisInvalidasException;
import br.com.fiap.restaurante_api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public LoginResponseDTO autenticar(LoginRequestDTO dto) {
        String loginNormalizado = dto.login().trim();
        Usuario usuario = usuarioRepository.findByLogin(loginNormalizado)
                .orElseThrow(() -> new CredenciaisInvalidasException("Login ou senha inválidos"));
        if (!passwordEncoder.matches(dto.senha(), usuario.getSenha())) {
            throw new CredenciaisInvalidasException("Login ou senha inválidos");
        }
        UsuarioLogadoDTO usuarioLogado = new UsuarioLogadoDTO(
                usuario.getId(),
                usuario.getNome(),
                usuario.getLogin(),
                usuario.getTipo()
        );
        return new LoginResponseDTO("Login válido", usuarioLogado);
    }

}
