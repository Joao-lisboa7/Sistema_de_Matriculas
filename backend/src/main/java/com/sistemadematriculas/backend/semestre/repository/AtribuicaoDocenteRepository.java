package com.sistemadematriculas.backend.semestre.repository;

import com.sistemadematriculas.backend.semestre.model.AtribuicaoDocente;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AtribuicaoDocenteRepository extends MongoRepository<AtribuicaoDocente, String> {

    List<AtribuicaoDocente> findBySemestreId(String semestreId);

    List<AtribuicaoDocente> findByProfessorId(String professorId);

    void deleteBySemestreId(String semestreId);
}
