package br.com.fiap.restaurante_api.repository;

import br.com.fiap.restaurante_api.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositório Spring Data JPA para consultas e persistência de {@link Usuario}.
 */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    boolean existsByEmail(String email);

    boolean existsByLogin(String login);

    boolean existsByEmailAndIdNot(String email, Long id);

    boolean existsByLoginAndIdNot(String login, Long id);

    Optional<Usuario> findByLogin(String login);

    List<Usuario> findByNomeContainingIgnoreCase(String nome);
}
