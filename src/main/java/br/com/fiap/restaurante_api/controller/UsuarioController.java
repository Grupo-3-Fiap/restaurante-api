package br.com.fiap.restaurante_api.controller;

import br.com.fiap.restaurante_api.dto.TrocaSenhaRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioRequestDTO;
import br.com.fiap.restaurante_api.dto.UsuarioAtualizacaoDTO;
import br.com.fiap.restaurante_api.dto.UsuarioResponseDTO;
import br.com.fiap.restaurante_api.service.UsuarioService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UsuarioController implements UsuarioApiDoc {
    private static final Logger logger = LoggerFactory.getLogger(UsuarioController.class);
    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @Override
    @GetMapping
    public ResponseEntity<List<UsuarioResponseDTO>> buscarPorNome(
            @RequestParam(required = false) String nome
    ) {
        logger.info("GET /api/v1/users");
        return ResponseEntity.ok(usuarioService.buscarPorNome(nome));
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> buscarPorId(@PathVariable Long id) {
        logger.info("GET /api/v1/users/{}", id);
        return ResponseEntity.ok(usuarioService.buscarPorId(id));
    }

    @Override
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        logger.info("DELETE /api/v1/users/{}", id);
        usuarioService.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @Override
    @PutMapping("/{id}")
    public ResponseEntity<UsuarioResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody UsuarioAtualizacaoDTO dto
    ) {
        logger.info("PUT /api/v1/users/{}", id);
        return ResponseEntity.ok(usuarioService.atualizar(id, dto));
    }

    @Override
    @PostMapping
    public ResponseEntity<UsuarioResponseDTO> cadastrar(
            @Valid @RequestBody
            UsuarioRequestDTO usuarioRequestDTO
    ) {
        logger.info("POST /api/v1/users");
        UsuarioResponseDTO response = usuarioService.cadastrar(usuarioRequestDTO);
        URI location = UriComponentsBuilder.fromPath("/api/v1/users/{id}")
                .buildAndExpand(response.id())
                .toUri();
        return ResponseEntity.created(location).body(response);
    }

    @Override
    @PatchMapping("/{id}/password")
    public ResponseEntity<Void> alterarSenha(
            @PathVariable Long id,
            @Valid @RequestBody TrocaSenhaRequestDTO dto
    ) {
        logger.info("PATCH /api/v1/users/{}/password", id);
        usuarioService.alterarSenha(id, dto);
        return ResponseEntity.noContent().build();
    }
}
