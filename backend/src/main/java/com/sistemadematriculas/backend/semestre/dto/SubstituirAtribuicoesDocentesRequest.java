package com.sistemadematriculas.backend.semestre.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SubstituirAtribuicoesDocentesRequest(
        @NotNull(message = "Campo obrigatório.") List<@Valid AtribuicaoDocenteItemRequest> atribuicoes) {
}
