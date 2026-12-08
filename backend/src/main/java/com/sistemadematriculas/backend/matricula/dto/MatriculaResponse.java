package com.sistemadematriculas.backend.matricula.dto;

import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;

public record MatriculaResponse(
        String id, String disciplinaId, String nome, TipoMatricula tipo, SituacaoMatricula situacao) {
}
