package com.sistemadematriculas.backend.aluno.controller;

import com.sistemadematriculas.backend.aluno.dto.DisciplinaOfertadaResponse;
import com.sistemadematriculas.backend.aluno.service.DisciplinaOfertadaService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/aluno")
public class DisciplinaOfertadaController {

    private final DisciplinaOfertadaService disciplinaOfertadaService;

    public DisciplinaOfertadaController(DisciplinaOfertadaService disciplinaOfertadaService) {
        this.disciplinaOfertadaService = disciplinaOfertadaService;
    }

    @GetMapping("/disciplinas-ofertadas")
    public List<DisciplinaOfertadaResponse> listar(Authentication authentication) {
        return disciplinaOfertadaService.listar(authentication.getName());
    }
}
