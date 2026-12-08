package com.sistemadematriculas.backend.matricula.repository;

import com.sistemadematriculas.backend.matricula.model.OfertaSemestre;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OfertaSemestreRepository extends MongoRepository<OfertaSemestre, String> {

    Optional<OfertaSemestre> findBySemestreIdAndDisciplinaId(String semestreId, String disciplinaId);

    boolean existsBySemestreIdAndDisciplinaId(String semestreId, String disciplinaId);
}
