package com.sistemadematriculas.backend.professor.dto;

import java.util.List;

public record DisciplinaProfessorResponse(
        String semestreId,
        int semestreAno,
        int semestrePeriodo,
        String disciplinaId,
        String codigo,
        String nome,
        List<AlunoMatriculadoResponse> alunos,
        int totalAlunos) {
}
