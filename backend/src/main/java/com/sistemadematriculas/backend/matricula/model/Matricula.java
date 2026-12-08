package com.sistemadematriculas.backend.matricula.model;

import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "matriculas")
@CompoundIndex(
        name = "aluno_disciplina_semestre_unique",
        def = "{'alunoId': 1, 'disciplinaId': 1, 'semestreId': 1}",
        unique = true)
public class Matricula {

    @Id
    private String id;

    private String alunoId;
    private String disciplinaId;
    private String semestreId;
    private TipoMatricula tipo;
    private SituacaoMatricula situacao;

    public Matricula() {
    }

    public Matricula(
            String id,
            String alunoId,
            String disciplinaId,
            String semestreId,
            TipoMatricula tipo,
            SituacaoMatricula situacao) {
        this.id = id;
        this.alunoId = alunoId;
        this.disciplinaId = disciplinaId;
        this.semestreId = semestreId;
        this.tipo = tipo;
        this.situacao = situacao;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(String alunoId) {
        this.alunoId = alunoId;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(String disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getSemestreId() {
        return semestreId;
    }

    public void setSemestreId(String semestreId) {
        this.semestreId = semestreId;
    }

    public TipoMatricula getTipo() {
        return tipo;
    }

    public void setTipo(TipoMatricula tipo) {
        this.tipo = tipo;
    }

    public SituacaoMatricula getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoMatricula situacao) {
        this.situacao = situacao;
    }
}
