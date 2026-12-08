package com.sistemadematriculas.backend.curso.repository;

import com.sistemadematriculas.backend.curso.model.Curso;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface CursoRepository extends MongoRepository<Curso, String> {
}
