package com.sistemadematriculas.backend.periodo.model;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "periodos_matricula")
public class PeriodoMatricula {

    @Id
    private String id;

    @Indexed(unique = true)
    private String semestreId;

    private LocalDate dataInicio;
    private LocalDate dataFim;
    private boolean aberto;

    public PeriodoMatricula() {
    }

    public PeriodoMatricula(
            String id, String semestreId, LocalDate dataInicio, LocalDate dataFim, boolean aberto) {
        this.id = id;
        this.semestreId = semestreId;
        this.dataInicio = dataInicio;
        this.dataFim = dataFim;
        this.aberto = aberto;
    }

    public boolean estaAberto(LocalDate data) {
        return aberto && !data.isBefore(dataInicio) && !data.isAfter(dataFim);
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

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFim() {
        return dataFim;
    }

    public void setDataFim(LocalDate dataFim) {
        this.dataFim = dataFim;
    }

    public boolean isAberto() {
        return aberto;
    }

    public void setAberto(boolean aberto) {
        this.aberto = aberto;
    }
}
