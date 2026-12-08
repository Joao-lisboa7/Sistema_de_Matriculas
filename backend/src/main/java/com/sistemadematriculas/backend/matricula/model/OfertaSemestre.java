package com.sistemadematriculas.backend.matricula.model;

import com.sistemadematriculas.backend.matricula.enums.SituacaoOferta;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ofertas_semestre")
@CompoundIndex(
        name = "semestre_disciplina_oferta_unique",
        def = "{'semestreId': 1, 'disciplinaId': 1}",
        unique = true)
public class OfertaSemestre {

    @Id
    private String id;

    private String semestreId;
    private String disciplinaId;
    private SituacaoOferta situacao;

    public OfertaSemestre() {
    }

    public OfertaSemestre(String id, String semestreId, String disciplinaId, SituacaoOferta situacao) {
        this.id = id;
        this.semestreId = semestreId;
        this.disciplinaId = disciplinaId;
        this.situacao = situacao;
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

    public SituacaoOferta getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoOferta situacao) {
        this.situacao = situacao;
    }
}
