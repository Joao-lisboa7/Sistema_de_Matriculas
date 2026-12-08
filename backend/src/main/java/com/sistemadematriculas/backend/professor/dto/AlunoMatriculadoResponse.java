package com.sistemadematriculas.backend.professor.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record AlunoMatriculadoResponse(String id, String nome, String matricula) {
}
