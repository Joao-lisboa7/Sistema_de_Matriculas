package com.sistemadematriculas.backend.semestre.dto;

import java.util.List;

public record SemestreResponse(String id, int ano, int periodo, List<String> disciplinaIds) {
}
