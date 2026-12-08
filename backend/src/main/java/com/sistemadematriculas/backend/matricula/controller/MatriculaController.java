package com.sistemadematriculas.backend.matricula.controller;

import com.sistemadematriculas.backend.matricula.dto.MatriculaRequest;
import com.sistemadematriculas.backend.matricula.dto.MatriculaResponse;
import com.sistemadematriculas.backend.matricula.service.MatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aluno")
public class MatriculaController {

    private final MatriculaService matriculaService;

    public MatriculaController(MatriculaService matriculaService) {
        this.matriculaService = matriculaService;
    }

    @GetMapping("/semestres/{semestreId}/matriculas")
    public List<MatriculaResponse> listar(
            Authentication authentication, @PathVariable String semestreId) {
        return matriculaService.listar(authentication.getName(), semestreId);
    }

    @PostMapping("/semestres/{semestreId}/matriculas")
    public ResponseEntity<List<MatriculaResponse>> matricular(
            Authentication authentication,
            @PathVariable String semestreId,
            @Valid @RequestBody MatriculaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(matriculaService.matricular(authentication.getName(), semestreId, request));
    }

    @DeleteMapping("/matriculas/{matriculaId}")
    public MatriculaResponse cancelar(Authentication authentication, @PathVariable String matriculaId) {
        return matriculaService.cancelar(authentication.getName(), matriculaId);
    }
}
