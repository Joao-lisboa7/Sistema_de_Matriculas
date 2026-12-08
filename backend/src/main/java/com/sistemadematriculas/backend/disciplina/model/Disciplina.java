package com.sistemadematriculas.backend.disciplina.model;

import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "disciplinas")
public class Disciplina {

    @Id
    private String id;

    @Indexed(unique = true)
    private String codigo;

    private String nome;
    private int creditos;
    private String cursoId;
    private int limiteVagas = 60;
    private int minimoAlunos = 3;
    private SituacaoDisciplina situacao = SituacaoDisciplina.PLANEJADA;

    public Disciplina() {
    }

    public Disciplina(String id, String codigo, String nome, int creditos, String cursoId) {
        this.id = id;
        this.codigo = codigo;
        this.nome = nome;
        this.creditos = creditos;
        this.cursoId = cursoId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public int getCreditos() {
        return creditos;
    }

    public void setCreditos(int creditos) {
        this.creditos = creditos;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }

    public int getLimiteVagas() {
        return limiteVagas;
    }

    public void setLimiteVagas(int limiteVagas) {
        this.limiteVagas = limiteVagas;
    }

    public int getMinimoAlunos() {
        return minimoAlunos;
    }

    public void setMinimoAlunos(int minimoAlunos) {
        this.minimoAlunos = minimoAlunos;
    }

    public SituacaoDisciplina getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoDisciplina situacao) {
        this.situacao = situacao;
    }
}
