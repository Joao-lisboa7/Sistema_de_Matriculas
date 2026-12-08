package com.sistemadematriculas.backend.semestre.controller;

import com.sistemadematriculas.backend.semestre.dto.CurriculoRequest;
import com.sistemadematriculas.backend.semestre.dto.SemestreRequest;
import com.sistemadematriculas.backend.semestre.dto.SemestreResponse;
import com.sistemadematriculas.backend.semestre.service.SemestreService;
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
@RequestMapping("/api/semestres")
public class SemestreController {

    private final SemestreService semestreService;

    public SemestreController(SemestreService semestreService) {
        this.semestreService = semestreService;
    }

    @GetMapping
    public List<SemestreResponse> listar() {
        return semestreService.listar();
    }

    @PostMapping
    public ResponseEntity<SemestreResponse> criar(@Valid @RequestBody SemestreRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(semestreService.criar(request));
    }

    @PutMapping("/{semestreId}/curriculo")
    public SemestreResponse substituirCurriculo(
            @PathVariable String semestreId, @Valid @RequestBody CurriculoRequest request) {
        return semestreService.substituirCurriculo(semestreId, request);
    }
}
