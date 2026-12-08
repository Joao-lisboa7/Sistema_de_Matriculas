package com.sistemadematriculas.backend.semestre.repository;

import com.sistemadematriculas.backend.semestre.model.Semestre;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SemestreRepository extends MongoRepository<Semestre, String> {

    boolean existsByAnoAndPeriodo(int ano, int periodo);

    boolean existsByDisciplinaIdsContaining(String disciplinaId);
}
