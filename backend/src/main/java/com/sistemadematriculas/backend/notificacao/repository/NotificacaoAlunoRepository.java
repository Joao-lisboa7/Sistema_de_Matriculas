package com.sistemadematriculas.backend.notificacao.repository;

import com.sistemadematriculas.backend.notificacao.model.NotificacaoAluno;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface NotificacaoAlunoRepository extends MongoRepository<NotificacaoAluno, String> {

    List<NotificacaoAluno> findByAlunoIdOrderByCriadaEmDesc(String alunoId);

    Optional<NotificacaoAluno> findByAlunoIdAndSemestreIdAndDisciplinaId(
            String alunoId, String semestreId, String disciplinaId);
}
