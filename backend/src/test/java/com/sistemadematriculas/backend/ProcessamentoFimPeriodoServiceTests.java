package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.SituacaoOferta;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.model.OfertaSemestre;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import com.sistemadematriculas.backend.matricula.repository.OfertaSemestreRepository;
import com.sistemadematriculas.backend.matricula.service.ProcessamentoFimPeriodoService;
import com.sistemadematriculas.backend.notificacao.model.NotificacaoAluno;
import com.sistemadematriculas.backend.notificacao.repository.NotificacaoAlunoRepository;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ProcessamentoFimPeriodoServiceTests {

    private SemestreRepository semestreRepository;
    private DisciplinaRepository disciplinaRepository;
    private MatriculaRepository matriculaRepository;
    private MatriculaReferenceRepository matriculaReferenceRepository;
    private OfertaSemestreRepository ofertaRepository;
    private NotificacaoAlunoRepository notificacaoRepository;
    private ProcessamentoFimPeriodoService service;

    @BeforeEach
    void setUp() {
        semestreRepository = mock(SemestreRepository.class);
        disciplinaRepository = mock(DisciplinaRepository.class);
        matriculaRepository = mock(MatriculaRepository.class);
        matriculaReferenceRepository = mock(MatriculaReferenceRepository.class);
        ofertaRepository = mock(OfertaSemestreRepository.class);
        notificacaoRepository = mock(NotificacaoAlunoRepository.class);
        service = new ProcessamentoFimPeriodoService(
                semestreRepository,
                disciplinaRepository,
                matriculaRepository,
                matriculaReferenceRepository,
                ofertaRepository,
                notificacaoRepository);
    }

    @Test
    void tresAtivasEfetivamOfertaSemAlterarMatriculasOuDisciplinaGlobal() {
        configurarSemestre(List.of("disc-1"));
        when(matriculaReferenceRepository.contarAtivas("disc-1", "sem-1")).thenReturn(3L);
        when(ofertaRepository.save(any(OfertaSemestre.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.processar("sem-1");

        var captor = org.mockito.ArgumentCaptor.forClass(OfertaSemestre.class);
        verify(ofertaRepository).save(captor.capture());
        assertEquals(SituacaoOferta.EFETIVADA, captor.getValue().getSituacao());
        verify(matriculaRepository, never()).save(any(Matricula.class));
        verify(notificacaoRepository, never()).save(any(NotificacaoAluno.class));
    }

    @Test
    void duasAtivasCancelamOfertaInscricoesENotificamUmaVezMesmoAoReprocessar() {
        configurarSemestre(List.of("disc-1"));
        when(matriculaReferenceRepository.contarAtivas("disc-1", "sem-1")).thenReturn(2L);

        List<Matricula> ativas = new ArrayList<>(List.of(
                matricula("mat-1", "aluno-1"),
                matricula("mat-2", "aluno-2")));
        when(matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                        "sem-1", "disc-1", SituacaoMatricula.ATIVA))
                .thenAnswer(invocation -> ativas.stream()
                        .filter(matricula -> matricula.getSituacao() == SituacaoMatricula.ATIVA)
                        .toList());
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(invocation -> invocation.getArgument(0));

        final List<NotificacaoAluno> notificacoes = new ArrayList<>();
        when(notificacaoRepository.findByAlunoIdAndSemestreIdAndDisciplinaId(
                        any(), org.mockito.ArgumentMatchers.eq("sem-1"), org.mockito.ArgumentMatchers.eq("disc-1")))
                .thenAnswer(invocation -> notificacoes.stream()
                        .filter(notificacao -> notificacao.getAlunoId().equals(invocation.getArgument(0)))
                        .findFirst());
        when(notificacaoRepository.save(any(NotificacaoAluno.class))).thenAnswer(invocation -> {
            NotificacaoAluno notificacao = invocation.getArgument(0);
            notificacao.setId("notice-" + notificacao.getAlunoId());
            notificacoes.add(notificacao);
            return notificacao;
        });
        when(ofertaRepository.save(any(OfertaSemestre.class))).thenAnswer(invocation -> {
            OfertaSemestre oferta = invocation.getArgument(0);
            oferta.setId("offer-1");
            when(ofertaRepository.findBySemestreIdAndDisciplinaId("sem-1", "disc-1"))
                    .thenReturn(Optional.of(oferta));
            return oferta;
        });
        when(ofertaRepository.findBySemestreIdAndDisciplinaId("sem-1", "disc-1"))
                .thenReturn(Optional.empty());

        service.processar("sem-1");
        service.processar("sem-1");

        assertEquals(2, notificacoes.size());
        assertEquals("Disciplina cancelada", notificacoes.getFirst().getTitulo());
        assertEquals("sem-1", notificacoes.getFirst().getSemestreId());
        assertEquals("disc-1", notificacoes.getFirst().getDisciplinaId());
        assertEquals(2, notificacoes.stream().filter(notificacao -> !notificacao.isLida()).count());
        assertEquals(2, ativas.stream().filter(matricula ->
                matricula.getSituacao() == SituacaoMatricula.CANCELADA).count());
        verify(notificacaoRepository, times(2)).save(any(NotificacaoAluno.class));
        verify(matriculaRepository, times(2)).save(any(Matricula.class));
        verify(ofertaRepository).save(any(OfertaSemestre.class));
    }

    @Test
    void ofertaJaProcessadaNaoRecontaEContinuaCancelandoAtivasPendentes() {
        configurarSemestre(List.of("disc-1"));
        OfertaSemestre oferta =
                new OfertaSemestre("offer-1", "sem-1", "disc-1", SituacaoOferta.CANCELADA);
        when(ofertaRepository.findBySemestreIdAndDisciplinaId("sem-1", "disc-1"))
                .thenReturn(Optional.of(oferta));
        Matricula active = matricula("mat-1", "aluno-1");
        when(matriculaRepository.findBySemestreIdAndDisciplinaIdAndSituacao(
                        "sem-1", "disc-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of(active));
        when(notificacaoRepository.findByAlunoIdAndSemestreIdAndDisciplinaId(
                        "aluno-1", "sem-1", "disc-1"))
                .thenReturn(Optional.of(new NotificacaoAluno()));

        service.processar("sem-1");

        verify(matriculaReferenceRepository, never()).contarAtivas("disc-1", "sem-1");
        verify(notificacaoRepository, never()).save(any(NotificacaoAluno.class));
        verify(matriculaRepository).save(active);
    }

    private void configurarSemestre(List<String> disciplinaIds) {
        when(semestreRepository.findById("sem-1"))
                .thenReturn(Optional.of(new Semestre("sem-1", 2026, 1, disciplinaIds)));
        when(disciplinaRepository.findById("disc-1"))
                .thenReturn(Optional.of(new Disciplina("disc-1", "CS1", "Fundamentos", 4, "curso-1")));
        when(ofertaRepository.findBySemestreIdAndDisciplinaId("sem-1", "disc-1"))
                .thenReturn(Optional.empty());
    }

    private Matricula matricula(String id, String alunoId) {
        return new Matricula(
                id, alunoId, "disc-1", "sem-1", TipoMatricula.OBRIGATORIA, SituacaoMatricula.ATIVA);
    }
}
