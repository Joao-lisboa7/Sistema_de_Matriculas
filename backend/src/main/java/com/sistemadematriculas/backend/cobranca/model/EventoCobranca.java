package com.sistemadematriculas.backend.cobranca.model;

import com.sistemadematriculas.backend.cobranca.enums.EstadoEventoCobranca;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "outbox_cobranca")
public class EventoCobranca {

    @Id
    private String id;

    private String alunoId;
    private String semestreId;
    private List<String> disciplinaIds = new ArrayList<>();

    @Indexed
    private EstadoEventoCobranca estado;

    private int tentativas;
    private String ultimoErro;
    private Instant proximaTentativaEm;
    private Instant criadoEm;
    private Instant enviadoEm;

    public EventoCobranca() {
    }

    public EventoCobranca(
            String id,
            String alunoId,
            String semestreId,
            List<String> disciplinaIds,
            EstadoEventoCobranca estado,
            int tentativas,
            String ultimoErro,
            Instant proximaTentativaEm,
            Instant criadoEm,
            Instant enviadoEm) {
        this.id = id;
        this.alunoId = alunoId;
        this.semestreId = semestreId;
        this.disciplinaIds = disciplinaIds == null ? new ArrayList<>() : new ArrayList<>(disciplinaIds);
        this.estado = estado;
        this.tentativas = tentativas;
        this.ultimoErro = ultimoErro;
        this.proximaTentativaEm = proximaTentativaEm;
        this.criadoEm = criadoEm;
        this.enviadoEm = enviadoEm;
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

    public String getSemestreId() {
        return semestreId;
    }

    public void setSemestreId(String semestreId) {
        this.semestreId = semestreId;
    }

    public List<String> getDisciplinaIds() {
        return disciplinaIds;
    }

    public void setDisciplinaIds(List<String> disciplinaIds) {
        this.disciplinaIds = disciplinaIds == null ? new ArrayList<>() : new ArrayList<>(disciplinaIds);
    }

    public EstadoEventoCobranca getEstado() {
        return estado;
    }

    public void setEstado(EstadoEventoCobranca estado) {
        this.estado = estado;
    }

    public int getTentativas() {
        return tentativas;
    }

    public void setTentativas(int tentativas) {
        this.tentativas = tentativas;
    }

    public String getUltimoErro() {
        return ultimoErro;
    }

    public void setUltimoErro(String ultimoErro) {
        this.ultimoErro = ultimoErro;
    }

    public Instant getProximaTentativaEm() {
        return proximaTentativaEm;
    }

    public void setProximaTentativaEm(Instant proximaTentativaEm) {
        this.proximaTentativaEm = proximaTentativaEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm) {
        this.criadoEm = criadoEm;
    }

    public Instant getEnviadoEm() {
        return enviadoEm;
    }

    public void setEnviadoEm(Instant enviadoEm) {
        this.enviadoEm = enviadoEm;
    }
}
