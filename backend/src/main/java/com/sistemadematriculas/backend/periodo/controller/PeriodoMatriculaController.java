package com.sistemadematriculas.backend.periodo.controller;

import com.sistemadematriculas.backend.periodo.dto.AtualizarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.dto.CriarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.dto.PeriodoMatriculaResponse;
import com.sistemadematriculas.backend.periodo.service.PeriodoMatriculaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/periodos-matricula")
public class PeriodoMatriculaController {

    private final PeriodoMatriculaService periodoService;

    public PeriodoMatriculaController(PeriodoMatriculaService periodoService) {
        this.periodoService = periodoService;
    }

    @GetMapping
    public List<PeriodoMatriculaResponse> listar() {
        return periodoService.listar();
    }

    @PostMapping
    public ResponseEntity<PeriodoMatriculaResponse> criar(
            @Valid @RequestBody CriarPeriodoMatriculaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(periodoService.criar(request));
    }

    @PutMapping("/{periodoId}")
    public PeriodoMatriculaResponse atualizar(
            @PathVariable String periodoId, @Valid @RequestBody AtualizarPeriodoMatriculaRequest request) {
        return periodoService.atualizar(periodoId, request);
    }

    @PostMapping("/{periodoId}/abrir")
    public PeriodoMatriculaResponse abrir(@PathVariable String periodoId) {
        return periodoService.abrir(periodoId);
    }

    @PostMapping("/{periodoId}/encerrar")
    public PeriodoMatriculaResponse encerrar(@PathVariable String periodoId) {
        return periodoService.encerrar(periodoId);
    }
}
