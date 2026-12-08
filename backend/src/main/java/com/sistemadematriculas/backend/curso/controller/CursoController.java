package com.sistemadematriculas.backend.curso.controller;

import com.sistemadematriculas.backend.curso.dto.CursoRequest;
import com.sistemadematriculas.backend.curso.dto.CursoResponse;
import com.sistemadematriculas.backend.curso.service.CursoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    public List<CursoResponse> listar() {
        return cursoService.listar();
    }

    @PostMapping
    public ResponseEntity<CursoResponse> criar(@Valid @RequestBody CursoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.criar(request));
    }

    @PutMapping("/{cursoId}")
    public CursoResponse atualizar(@PathVariable String cursoId, @Valid @RequestBody CursoRequest request) {
        return cursoService.atualizar(cursoId, request);
    }

    @DeleteMapping("/{cursoId}")
    public ResponseEntity<Void> excluir(@PathVariable String cursoId) {
        cursoService.excluir(cursoId);
        return ResponseEntity.noContent().build();
    }
}
