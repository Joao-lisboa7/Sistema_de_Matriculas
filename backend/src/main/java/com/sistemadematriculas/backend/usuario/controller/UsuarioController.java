package com.sistemadematriculas.backend.usuario.controller;

import com.sistemadematriculas.backend.usuario.dto.CriarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AlterarSenhaUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AtualizarStatusUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.AtualizarUsuarioRequest;
import com.sistemadematriculas.backend.usuario.dto.UsuarioAdminResponse;
import com.sistemadematriculas.backend.usuario.dto.UsuarioResponse;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public List<UsuarioAdminResponse> listar() {
        return usuarioService.listar();
    }

    @PostMapping
    public ResponseEntity<UsuarioResponse> criar(@Valid @RequestBody CriarUsuarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.criar(request));
    }

    @PutMapping("/{usuarioId}")
    public UsuarioAdminResponse atualizar(
            @PathVariable String usuarioId, @Valid @RequestBody AtualizarUsuarioRequest request) {
        return usuarioService.atualizar(usuarioId, request);
    }

    @PatchMapping("/{usuarioId}/status")
    public UsuarioAdminResponse atualizarStatus(
            @PathVariable String usuarioId, @Valid @RequestBody AtualizarStatusUsuarioRequest request) {
        return usuarioService.atualizarStatus(usuarioId, request);
    }

    @PutMapping("/{usuarioId}/senha")
    public ResponseEntity<Void> alterarSenha(
            @PathVariable String usuarioId, @Valid @RequestBody AlterarSenhaUsuarioRequest request) {
        usuarioService.alterarSenha(usuarioId, request);
        return ResponseEntity.noContent().build();
    }
}
