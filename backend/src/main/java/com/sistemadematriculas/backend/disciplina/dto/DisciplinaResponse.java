package com.sistemadematriculas.backend.disciplina.dto;

import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;

public record DisciplinaResponse(
        String id,
        String codigo,
        String nome,
        int creditos,
        String cursoId,
        SituacaoDisciplina situacao) {
}
