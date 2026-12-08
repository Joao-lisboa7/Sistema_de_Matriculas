package com.sistemadematriculas.backend.notificacao.model;

import java.time.Instant;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "notificacoes_aluno")
@CompoundIndex(
        name = "aluno_semestre_disciplina_notificacao_unique",
        def = "{'alunoId': 1, 'semestreId': 1, 'disciplinaId': 1}",
        unique = true)
public class NotificacaoAluno {

    @Id
    private String id;

    private String alunoId;
    private String titulo;
    private String mensagem;
    private Instant criadaEm;
    private boolean lida;
    private String semestreId;
    private String disciplinaId;

    public NotificacaoAluno() {
    }

    public NotificacaoAluno(
            String id,
            String alunoId,
            String titulo,
            String mensagem,
            Instant criadaEm,
            boolean lida,
            String semestreId,
            String disciplinaId) {
        this.id = id;
        this.alunoId = alunoId;
        this.titulo = titulo;
        this.mensagem = mensagem;
        this.criadaEm = criadaEm;
        this.lida = lida;
        this.semestreId = semestreId;
        this.disciplinaId = disciplinaId;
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

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getMensagem() {
        return mensagem;
    }

    public void setMensagem(String mensagem) {
        this.mensagem = mensagem;
    }

    public Instant getCriadaEm() {
        return criadaEm;
    }

    public void setCriadaEm(Instant criadaEm) {
        this.criadaEm = criadaEm;
    }

    public boolean isLida() {
        return lida;
    }

    public void setLida(boolean lida) {
        this.lida = lida;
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
}
