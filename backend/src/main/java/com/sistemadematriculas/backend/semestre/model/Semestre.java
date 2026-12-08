package com.sistemadematriculas.backend.semestre.model;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "semestres")
@CompoundIndex(name = "ano_periodo_unique", def = "{'ano': 1, 'periodo': 1}", unique = true)
public class Semestre {

    @Id
    private String id;

    private int ano;
    private int periodo;
    private List<String> disciplinaIds = new ArrayList<>();

    public Semestre() {
    }

    public Semestre(String id, int ano, int periodo, List<String> disciplinaIds) {
        this.id = id;
        this.ano = ano;
        this.periodo = periodo;
        this.disciplinaIds = disciplinaIds == null ? new ArrayList<>() : new ArrayList<>(disciplinaIds);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getAno() {
        return ano;
    }

    public void setAno(int ano) {
        this.ano = ano;
    }

    public int getPeriodo() {
        return periodo;
    }

    public void setPeriodo(int periodo) {
        this.periodo = periodo;
    }

    public List<String> getDisciplinaIds() {
        return disciplinaIds;
    }

    public void setDisciplinaIds(List<String> disciplinaIds) {
        this.disciplinaIds = disciplinaIds == null ? new ArrayList<>() : new ArrayList<>(disciplinaIds);
    }
}
