package com.sistemadematriculas.backend.periodo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CriarPeriodoMatriculaRequest(
        @NotBlank(message = "Campo obrigatório.") String semestreId,
        @NotNull(message = "Campo obrigatório.") LocalDate dataInicio,
        @NotNull(message = "Campo obrigatório.") LocalDate dataFim) {
}
