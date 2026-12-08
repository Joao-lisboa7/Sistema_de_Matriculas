package com.sistemadematriculas.backend.periodo.dto;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AtualizarPeriodoMatriculaRequest(
        @NotNull(message = "Campo obrigatório.") LocalDate dataInicio,
        @NotNull(message = "Campo obrigatório.") LocalDate dataFim) {
}
