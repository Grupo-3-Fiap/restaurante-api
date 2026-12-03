package br.com.fiap.restaurante_api.service;

import br.com.fiap.restaurante_api.domain.Endereco;
import br.com.fiap.restaurante_api.domain.Usuario;
import br.com.fiap.restaurante_api.dto.EnderecoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.exception.EmailJaCadastradoException;
import br.com.fiap.restaurante_api.exception.LoginJaCadastradoException;
import br.com.fiap.restaurante_api.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UsuarioResponseDTO cadastrar(UsuarioRequestDTO dto) {
        if (usuarioRepository.existsByEmail(dto.email())) {
            throw new EmailJaCadastradoException("E-mail já cadastrado");
        }
        if (usuarioRepository.existsByLogin(dto.login())) {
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
                .email(dto.email())
                .login(dto.login())
                .senha(passwordEncoder.encode(dto.senha()))
                .tipo(dto.tipo())
                .endereco(endereco)
                .build();

        Usuario salvo = usuarioRepository.saveAndFlush(usuario);
        Endereco enderecoSalvo = salvo.getEndereco();

        return new UsuarioResponseDTO(
                salvo.getId(),
                salvo.getNome(),
                salvo.getEmail(),
                salvo.getLogin(),
                salvo.getTipo(),
                new EnderecoDTO(
                        enderecoSalvo.getRua(),
                        enderecoSalvo.getNumero(),
                        enderecoSalvo.getCidade(),
                        enderecoSalvo.getCep()
                ),
                salvo.getDataUltimaAlteracao()
        );
    }
}
