package com.sistemadematriculas.backend.periodo.dto;

import java.time.LocalDate;

public record PeriodoMatriculaResponse(
        String id, String semestreId, LocalDate dataInicio, LocalDate dataFim, boolean aberto) {
}
