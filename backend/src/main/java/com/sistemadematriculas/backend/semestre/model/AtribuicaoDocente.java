package com.sistemadematriculas.backend.semestre.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "atribuicoes_docentes")
@CompoundIndex(
        name = "semestre_disciplina_unique",
        def = "{'semestreId': 1, 'disciplinaId': 1}",
        unique = true)
public class AtribuicaoDocente {

    @Id
    private String id;

    private String semestreId;
    private String disciplinaId;
    private String professorId;

    public AtribuicaoDocente() {
    }

    public AtribuicaoDocente(String id, String semestreId, String disciplinaId, String professorId) {
        this.id = id;
        this.semestreId = semestreId;
        this.disciplinaId = disciplinaId;
        this.professorId = professorId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSemestreId() {
        return semestreId;
    }

    public void setSemestreId(String semestreId) {
        this.semestreId = semestreId;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(String disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getProfessorId() {
        return professorId;
    }

    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }
}
