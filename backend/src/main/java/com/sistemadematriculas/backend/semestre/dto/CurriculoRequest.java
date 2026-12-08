package com.sistemadematriculas.backend.semestre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record CurriculoRequest(
        @NotNull(message = "Campo obrigatório.") List<@NotBlank(message = "Identificador obrigatório.") String> disciplinaIds) {
}
