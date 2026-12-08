package com.sistemadematriculas.backend.disciplina.controller;

import com.sistemadematriculas.backend.disciplina.dto.DisciplinaRequest;
import com.sistemadematriculas.backend.disciplina.dto.DisciplinaResponse;
import com.sistemadematriculas.backend.disciplina.service.DisciplinaService;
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
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    public DisciplinaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    @GetMapping
    public List<DisciplinaResponse> listar() {
        return disciplinaService.listar();
    }

    @PostMapping
    public ResponseEntity<DisciplinaResponse> criar(@Valid @RequestBody DisciplinaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(disciplinaService.criar(request));
    }

    @PutMapping("/{disciplinaId}")
    public DisciplinaResponse atualizar(
            @PathVariable String disciplinaId, @Valid @RequestBody DisciplinaRequest request) {
        return disciplinaService.atualizar(disciplinaId, request);
    }

    @DeleteMapping("/{disciplinaId}")
    public ResponseEntity<Void> excluir(@PathVariable String disciplinaId) {
        disciplinaService.excluir(disciplinaId);
        return ResponseEntity.noContent().build();
    }
}
