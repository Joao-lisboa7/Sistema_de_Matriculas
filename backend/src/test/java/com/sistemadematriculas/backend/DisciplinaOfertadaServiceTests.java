package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.aluno.service.DisciplinaOfertadaService;
import com.sistemadematriculas.backend.aluno.dto.DisciplinaOfertadaResponse;
import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.matricula.repository.OfertaSemestreRepository;
import com.sistemadematriculas.backend.matricula.model.OfertaSemestre;
import com.sistemadematriculas.backend.matricula.enums.SituacaoOferta;
import com.sistemadematriculas.backend.periodo.model.PeriodoMatricula;
import com.sistemadematriculas.backend.periodo.repository.PeriodoMatriculaRepository;
import com.sistemadematriculas.backend.semestre.model.Semestre;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import com.sistemadematriculas.backend.usuario.service.UsuarioService;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class DisciplinaOfertadaServiceTests {

    private UsuarioService usuarioService;
    private SemestreRepository semestreRepository;
    private PeriodoMatriculaRepository periodoRepository;
    private DisciplinaRepository disciplinaRepository;
    private MatriculaReferenceRepository matriculaRepository;
    private OfertaSemestreRepository ofertaRepository;
    private DisciplinaOfertadaService service;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        semestreRepository = mock(SemestreRepository.class);
        periodoRepository = mock(PeriodoMatriculaRepository.class);
        disciplinaRepository = mock(DisciplinaRepository.class);
        matriculaRepository = mock(MatriculaReferenceRepository.class);
        ofertaRepository = mock(OfertaSemestreRepository.class);
        service = new DisciplinaOfertadaService(
                usuarioService,
                semestreRepository,
                periodoRepository,
                disciplinaRepository,
                matriculaRepository,
                ofertaRepository);
    }

    @Test
    void alunoLegadoSemCursoRecebe409SemConsultarCurriculo() {
        Usuario aluno = aluno(null);
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno);

        ResponseStatusException erro =
                assertThrows(ResponseStatusException.class, () -> service.listar("aluno.login"));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(semestreRepository, never()).findAll();
    }

    @Test
    void semPeriodoAtualAbertoRetornaListaVazia() {
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno("curso-1"));
        when(semestreRepository.findAll()).thenReturn(List.of(
                new Semestre("sem-1", 2026, 1, List.of("disc-1"))));
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(new PeriodoMatricula(
                "periodo-1",
                "sem-1",
                LocalDate.now().minusDays(5),
                LocalDate.now().plusDays(5),
                false)));

        assertTrue(service.listar("aluno.login").isEmpty());
        verify(disciplinaRepository, never()).findAllById(org.mockito.ArgumentMatchers.anyIterable());
    }

    @Test
    void periodoAbertoForaDoIntervaloNaoOfereceDisciplinas() {
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno("curso-1"));
        when(semestreRepository.findAll()).thenReturn(List.of(
                new Semestre("sem-1", 2026, 1, List.of("disc-1"))));
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(new PeriodoMatricula(
                "periodo-1",
                "sem-1",
                LocalDate.now().minusDays(10),
                LocalDate.now().minusDays(1),
                true)));

        assertTrue(service.listar("aluno.login").isEmpty());
        verify(disciplinaRepository, never()).findAllById(org.mockito.ArgumentMatchers.anyIterable());
    }

    @Test
    void listaApenasDisciplinasDoPeriodoAtivoComTipoVagasEStatusCorretos() {
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno("curso-1"));
        Semestre semestre = new Semestre("sem-1", 2026, 2, List.of("obrigatoria", "optativa", "lotada", "encerrada"));
        when(semestreRepository.findAll()).thenReturn(List.of(semestre));
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(new PeriodoMatricula(
                "periodo-1", "sem-1", LocalDate.now(), LocalDate.now(), true)));

        Disciplina obrigatoria = disciplina("obrigatoria", "curso-1", SituacaoDisciplina.ATIVA);
        Disciplina optativa = disciplina("optativa", "curso-2", SituacaoDisciplina.ATIVA);
        Disciplina lotada = disciplina("lotada", "curso-2", SituacaoDisciplina.ATIVA);
        Disciplina encerrada = disciplina("encerrada", "curso-1", SituacaoDisciplina.ENCERRADA);
        when(disciplinaRepository.findAllById(semestre.getDisciplinaIds()))
                .thenReturn(List.of(obrigatoria, optativa, lotada, encerrada));
        when(matriculaRepository.contarAtivas("obrigatoria", "sem-1")).thenReturn(1L);
        when(matriculaRepository.contarAtivas("optativa", "sem-1")).thenReturn(0L);
        when(matriculaRepository.contarAtivas("lotada", "sem-1")).thenReturn(60L);
        when(matriculaRepository.contarAtivas("encerrada", "sem-1")).thenReturn(2L);

        var ofertas = service.listar("aluno.login");

        assertEquals(4, ofertas.size());
        assertEquals("sem-1", ofertas.getFirst().semestreId());
        assertEquals(2026, ofertas.getFirst().semestreAno());
        assertEquals(2, ofertas.getFirst().semestrePeriodo());
        assertEquals(DisciplinaOfertadaResponse.TipoOferta.OBRIGATORIA, ofertas.get(0).tipo());
        assertEquals(DisciplinaOfertadaResponse.TipoOferta.OPTATIVA, ofertas.get(1).tipo());
        assertEquals(59, ofertas.get(0).vagasRestantes());
        assertEquals(0, ofertas.get(2).vagasRestantes());
        assertFalse(ofertas.get(0).inscricoesEncerradas());
        assertTrue(ofertas.get(2).inscricoesEncerradas());
        assertTrue(ofertas.get(3).inscricoesEncerradas());
    }

    @Test
    void ofertaProcessadaApareceEncerradaAindaQuePeriodoTenhaSidoReaberto() {
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno("curso-1"));
        when(semestreRepository.findAll()).thenReturn(List.of(
                new Semestre("sem-1", 2026, 2, List.of("disc-1"))));
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(new PeriodoMatricula(
                "periodo-1", "sem-1", LocalDate.now(), LocalDate.now(), true)));
        when(disciplinaRepository.findAllById(List.of("disc-1")))
                .thenReturn(List.of(disciplina("disc-1", "curso-1", SituacaoDisciplina.ATIVA)));
        when(ofertaRepository.existsBySemestreIdAndDisciplinaId("sem-1", "disc-1")).thenReturn(true);

        var offers = service.listar("aluno.login");

        assertTrue(offers.getFirst().inscricoesEncerradas());
    }

    private Usuario aluno(String cursoId) {
        Usuario aluno = new Usuario("aluno-1", "aluno.login", "Aluno", "aluno@example.test", Papel.ALUNO, "hash");
        aluno.setCursoId(cursoId);
        return aluno;
    }

    private Disciplina disciplina(String id, String cursoId, SituacaoDisciplina situacao) {
        Disciplina disciplina = new Disciplina(id, id.toUpperCase(), "Disciplina " + id, 4, cursoId);
        disciplina.setSituacao(situacao);
        return disciplina;
    }
}
