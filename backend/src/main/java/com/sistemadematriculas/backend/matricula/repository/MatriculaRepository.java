package com.sistemadematriculas.backend.matricula.repository;

import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface MatriculaRepository extends MongoRepository<Matricula, String> {

    List<Matricula> findByAlunoIdAndSemestreIdAndSituacao(
            String alunoId, String semestreId, SituacaoMatricula situacao);

    Optional<Matricula> findByAlunoIdAndDisciplinaIdAndSemestreId(
            String alunoId, String disciplinaId, String semestreId);

    List<Matricula> findBySemestreIdAndDisciplinaIdAndSituacao(
            String semestreId, String disciplinaId, SituacaoMatricula situacao);

    List<Matricula> findBySemestreIdAndDisciplinaIdAndSituacaoOrderById(
            String semestreId, String disciplinaId, SituacaoMatricula situacao);
}
