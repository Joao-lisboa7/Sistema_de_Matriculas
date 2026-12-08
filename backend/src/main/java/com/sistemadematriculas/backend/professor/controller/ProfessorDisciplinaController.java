package com.sistemadematriculas.backend.professor.controller;

import com.sistemadematriculas.backend.professor.dto.DisciplinaProfessorResponse;
import com.sistemadematriculas.backend.professor.service.ProfessorDisciplinaService;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/professor")
public class ProfessorDisciplinaController {

    private final ProfessorDisciplinaService professorDisciplinaService;

    public ProfessorDisciplinaController(ProfessorDisciplinaService professorDisciplinaService) {
        this.professorDisciplinaService = professorDisciplinaService;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaProfessorResponse> listar(Authentication authentication) {
        return professorDisciplinaService.listar(authentication.getName());
    }
}
