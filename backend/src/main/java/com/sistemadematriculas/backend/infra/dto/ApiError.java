package com.sistemadematriculas.backend.infra.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(String mensagem, Map<String, String> campos) {
}
