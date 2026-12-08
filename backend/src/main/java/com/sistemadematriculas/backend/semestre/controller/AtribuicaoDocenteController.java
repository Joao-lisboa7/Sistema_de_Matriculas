package com.sistemadematriculas.backend.semestre.controller;

import com.sistemadematriculas.backend.semestre.dto.AtribuicaoDocenteResponse;
import com.sistemadematriculas.backend.semestre.dto.SubstituirAtribuicoesDocentesRequest;
import com.sistemadematriculas.backend.semestre.service.AtribuicaoDocenteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/semestres/{semestreId}/atribuicoes-docentes")
public class AtribuicaoDocenteController {

    private final AtribuicaoDocenteService atribuicaoService;

    public AtribuicaoDocenteController(AtribuicaoDocenteService atribuicaoService) {
        this.atribuicaoService = atribuicaoService;
    }

    @GetMapping
    public List<AtribuicaoDocenteResponse> listar(@PathVariable String semestreId) {
        return atribuicaoService.listar(semestreId);
    }

    @PutMapping
    public List<AtribuicaoDocenteResponse> substituir(
            @PathVariable String semestreId,
            @Valid @RequestBody SubstituirAtribuicoesDocentesRequest request) {
        return atribuicaoService.substituir(semestreId, request);
    }
}
