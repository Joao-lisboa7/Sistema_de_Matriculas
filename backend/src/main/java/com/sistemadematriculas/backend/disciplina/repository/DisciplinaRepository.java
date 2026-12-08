package com.sistemadematriculas.backend.disciplina.repository;

import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DisciplinaRepository extends MongoRepository<Disciplina, String> {

    boolean existsByCodigo(String codigo);

    boolean existsByCodigoAndIdNot(String codigo, String id);

    boolean existsByCursoId(String cursoId);
}
