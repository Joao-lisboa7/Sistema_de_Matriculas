package com.sistemadematriculas.backend.matricula.service;

import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.SituacaoOferta;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.model.OfertaSemestre;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import com.sistemadematriculas.backend.matricula.repository.OfertaSemestreRepository;
import com.sistemadematriculas.backend.notificacao.model.NotificacaoAluno;
import com.sistemadematriculas.backend.notificacao.repository.NotificacaoAlunoRepository;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProcessamentoFimPeriodoService {

    private static final long MINIMO_ALUNOS = 3;

    private final SemestreRepository semestreRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final MatriculaReferenceRepository matriculaReferenceRepository;
    private final OfertaSemestreRepository ofertaRepository;
    private final NotificacaoAlunoRepository notificacaoRepository;

    public ProcessamentoFimPeriodoService(
            SemestreRepository semestreRepository,
            DisciplinaRepository disciplinaRepository,
            MatriculaRepository matriculaRepository,
            MatriculaReferenceRepository matriculaReferenceRepository,
            OfertaSemestreRepository ofertaRepository,
            NotificacaoAlunoRepository notificacaoRepository) {
        this.semestreRepository = semestreRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.matriculaReferenceRepository = matriculaReferenceRepository;
        this.ofertaRepository = ofertaRepository;
        this.notificacaoRepository = notificacaoRepository;
    }

    public void processar(String semestreId) {
        Semestre semestre = semestreRepository.findById(semestreId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Semestre não encontrado."));
        for (String disciplinaId : semestre.getDisciplinaIds()) {
            processarOferta(semestre, buscarDisciplina(disciplinaId));
        }
    }

    private void processarOferta(Semestre semestre, Disciplina disciplina) {
        OfertaSemestre oferta = ofertaRepository
                .findBySemestreIdAndDisciplinaId(semestre.getId(), disciplina.getId())
                .orElseGet(() -> criarOferta(semestre, disciplina));

        if (oferta.getSituacao() == SituacaoOferta.CANCELADA) {
            List<Matricula> ativas = matriculasAtivas(semestre.getId(), disciplina.getId());
            for (Matricula matricula : ativas) {
                criarNotificacaoSeAusente(matricula, semestre, disciplina);
            }
            for (Matricula matricula : ativas) {
                matricula.setSituacao(SituacaoMatricula.CANCELADA);
                matriculaRepository.save(matricula);
            }
        }
    }

    private OfertaSemestre criarOferta(Semestre semestre, Disciplina disciplina) {
        long ativas = matriculaReferenceRepository.contarAtivas(disciplina.getId(), semestre.getId());
        SituacaoOferta situacao = ativas >= MINIMO_ALUNOS
                ? SituacaoOferta.EFETIVADA
                : SituacaoOferta.CANCELADA;
        OfertaSemestre oferta = new OfertaSemestre(null, semestre.getId(), disciplina.getId(), situacao);
        try {
            return ofertaRepository.save(oferta);
        } catch (DuplicateKeyException exception) {
            return ofertaRepository.findBySemestreIdAndDisciplinaId(semestre.getId(), disciplina.getId())
                    .orElseThrow(() -> exception);
        }
    }

    private List<Matricula> matriculasAtivas(String semestreId, String disciplinaId) {
        return matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                semestreId, disciplinaId, SituacaoMatricula.ATIVA);
    }

    private void criarNotificacaoSeAusente(Matricula matricula, Semestre semestre, Disciplina disciplina) {
        if (notificacaoRepository.findByAlunoIdAndSemestreIdAndDisciplinaId(
                        matricula.getAlunoId(), semestre.getId(), disciplina.getId())
                .isPresent()) {
            return;
        }

        NotificacaoAluno notificacao = new NotificacaoAluno(
                null,
                matricula.getAlunoId(),
                "Disciplina cancelada",
                "A disciplina " + disciplina.getNome() + " foi cancelada neste semestre por não atingir o mínimo de alunos.",
                Instant.now(),
                false,
                semestre.getId(),
                disciplina.getId());
        try {
            notificacaoRepository.save(notificacao);
        } catch (DuplicateKeyException exception) {
            if (notificacaoRepository.findByAlunoIdAndSemestreIdAndDisciplinaId(
                            matricula.getAlunoId(), semestre.getId(), disciplina.getId())
                    .isEmpty()) {
                throw exception;
            }
        }
    }

    private Disciplina buscarDisciplina(String disciplinaId) {
        return disciplinaRepository.findById(disciplinaId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Disciplina não encontrada."));
    }
}
