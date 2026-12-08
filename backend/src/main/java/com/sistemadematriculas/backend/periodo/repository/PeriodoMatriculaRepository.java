package com.sistemadematriculas.backend.periodo.repository;

import com.sistemadematriculas.backend.periodo.model.PeriodoMatricula;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PeriodoMatriculaRepository extends MongoRepository<PeriodoMatricula, String> {

    boolean existsBySemestreId(String semestreId);

    Optional<PeriodoMatricula> findBySemestreId(String semestreId);

    List<PeriodoMatricula> findByAbertoTrue();
}
