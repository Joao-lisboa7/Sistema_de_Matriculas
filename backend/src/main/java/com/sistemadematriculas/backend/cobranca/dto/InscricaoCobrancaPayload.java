package com.sistemadematriculas.backend.cobranca.dto;

import java.util.List;

public record InscricaoCobrancaPayload(String alunoId, String semestreId, List<String> disciplinaIds) {
}
