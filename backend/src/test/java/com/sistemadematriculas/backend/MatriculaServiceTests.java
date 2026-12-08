package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.auth.enums.Papel;
import com.sistemadematriculas.backend.auth.model.Usuario;
import com.sistemadematriculas.backend.cobranca.service.OutboxCobrancaService;
import com.sistemadematriculas.backend.disciplina.enums.SituacaoDisciplina;
import com.sistemadematriculas.backend.disciplina.model.Disciplina;
import com.sistemadematriculas.backend.disciplina.repository.DisciplinaRepository;
import com.sistemadematriculas.backend.matricula.dto.MatriculaRequest;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.repository.MatriculaReferenceRepository;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import com.sistemadematriculas.backend.matricula.repository.OfertaSemestreRepository;
import com.sistemadematriculas.backend.matricula.model.OfertaSemestre;
import com.sistemadematriculas.backend.matricula.enums.SituacaoOferta;
import com.sistemadematriculas.backend.matricula.service.MatriculaService;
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

class MatriculaServiceTests {

    private UsuarioService usuarioService;
    private SemestreRepository semestreRepository;
    private PeriodoMatriculaRepository periodoRepository;
    private DisciplinaRepository disciplinaRepository;
    private MatriculaRepository matriculaRepository;
    private MatriculaReferenceRepository matriculaReferenceRepository;
    private OfertaSemestreRepository ofertaSemestreRepository;
    private OutboxCobrancaService outboxCobrancaService;
    private MatriculaService service;

    @BeforeEach
    void setUp() {
        usuarioService = mock(UsuarioService.class);
        semestreRepository = mock(SemestreRepository.class);
        periodoRepository = mock(PeriodoMatriculaRepository.class);
        disciplinaRepository = mock(DisciplinaRepository.class);
        matriculaRepository = mock(MatriculaRepository.class);
        matriculaReferenceRepository = mock(MatriculaReferenceRepository.class);
        ofertaSemestreRepository = mock(OfertaSemestreRepository.class);
        outboxCobrancaService = mock(OutboxCobrancaService.class);
        service = new MatriculaService(
                usuarioService,
                semestreRepository,
                periodoRepository,
                disciplinaRepository,
                matriculaRepository,
                matriculaReferenceRepository,
                ofertaSemestreRepository,
                outboxCobrancaService);

        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno("aluno-1", "curso-1"));
        when(semestreRepository.findById("sem-1")).thenReturn(Optional.of(semestre()));
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(periodo(true)));
        when(matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                        "aluno-1", "sem-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of());
        when(matriculaRepository.findByAlunoIdAndDisciplinaIdAndSemestreId(any(), any(), any()))
                .thenReturn(Optional.empty());
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(invocation -> {
            Matricula matricula = invocation.getArgument(0);
            if (matricula.getId() == null) {
                matricula.setId("mat-" + matricula.getDisciplinaId());
            }
            return matricula;
        });
    }

    @Test
    void criaLoteComTiposDerivadosDoCurso() {
        when(disciplinaRepository.findAllById(List.of("d-ob", "d-op")))
                .thenReturn(List.of(disciplina("d-ob", "curso-1"), disciplina("d-op", "curso-2")));

        var responses = service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob", "d-op")));

        assertEquals(2, responses.size());
        assertEquals(TipoMatricula.OBRIGATORIA, responses.get(0).tipo());
        assertEquals(TipoMatricula.OPTATIVA, responses.get(1).tipo());
        assertEquals(SituacaoMatricula.ATIVA, responses.get(0).situacao());
        var ordem = org.mockito.Mockito.inOrder(matriculaRepository, outboxCobrancaService);
        ordem.verify(matriculaRepository, org.mockito.Mockito.times(2)).save(any(Matricula.class));
        ordem.verify(outboxCobrancaService).registrarInscricaoConcluida("aluno-1", "sem-1");
    }

    @Test
    void listaSomenteMatriculasAtivasDoAlunoNoSemestre() {
        Matricula ativa = matricula("mat-1", "d-ob", TipoMatricula.OBRIGATORIA);
        when(matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                        "aluno-1", "sem-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of(ativa));
        when(disciplinaRepository.findAllById(List.of("d-ob")))
                .thenReturn(List.of(disciplina("d-ob", "curso-1")));

        var responses = service.listar("aluno.login", "sem-1");

        assertEquals(1, responses.size());
        assertEquals("Nome d-ob", responses.getFirst().nome());
        assertEquals(SituacaoMatricula.ATIVA, responses.getFirst().situacao());
        verify(matriculaRepository)
                .findByAlunoIdAndSemestreIdAndSituacao("aluno-1", "sem-1", SituacaoMatricula.ATIVA);
    }

    @Test
    void rejeitaLoteComIdDuplicadoOuDisciplinaInvalidaSemGravarParcialmente() {
        ResponseStatusException duplicate = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob", "d-ob"))));
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());

        when(disciplinaRepository.findAllById(List.of("d-ob", "d-unknown")))
                .thenReturn(List.of(disciplina("d-ob", "curso-1")));
        ResponseStatusException notFound = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob", "d-unknown"))));

        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());

        when(matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                        "aluno-1", "sem-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of(matricula("mat-existing", "d-ob", TipoMatricula.OBRIGATORIA)));
        when(disciplinaRepository.findAllById(List.of("d-ob")))
                .thenReturn(List.of(disciplina("d-ob", "curso-1")));
        ResponseStatusException activeDuplicate = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));
        assertEquals(HttpStatus.CONFLICT, activeDuplicate.getStatusCode());
        verify(matriculaRepository, never()).save(any(Matricula.class));
        verify(outboxCobrancaService, never()).registrarInscricaoConcluida(any(), any());
    }

    @Test
    void falhaAoPersistirLoteNaoCriaEventoDeCobranca() {
        when(disciplinaRepository.findAllById(List.of("d-ob")))
                .thenReturn(List.of(disciplina("d-ob", "curso-1")));
        when(matriculaRepository.save(any(Matricula.class)))
                .thenThrow(new org.springframework.dao.DuplicateKeyException("duplicate"));

        assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));

        verify(outboxCobrancaService, never()).registrarInscricaoConcluida(any(), any());
    }

    @Test
    void aplicaLimitesObrigatorioEOptativoContandoMatriculasAtivasExistentes() {
        when(matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                        "aluno-1", "sem-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of(
                        matricula("old-ob-1", "d-ob-old-1", TipoMatricula.OBRIGATORIA),
                        matricula("old-ob-2", "d-ob-old-2", TipoMatricula.OBRIGATORIA),
                        matricula("old-ob-3", "d-ob-old-3", TipoMatricula.OBRIGATORIA),
                        matricula("old-ob-4", "d-ob-old-4", TipoMatricula.OBRIGATORIA),
                        matricula("old-op-1", "d-op-old-1", TipoMatricula.OPTATIVA),
                        matricula("old-op-2", "d-op-old-2", TipoMatricula.OPTATIVA)));
        when(disciplinaRepository.findAllById(List.of("d-ob"))).thenReturn(List.of(disciplina("d-ob", "curso-1")));

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));

        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
        when(disciplinaRepository.findAllById(List.of("d-op")))
                .thenReturn(List.of(disciplina("d-op", "curso-2")));
        erro = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-op"))));
        assertEquals(HttpStatus.BAD_REQUEST, erro.getStatusCode());
        verify(matriculaRepository, never()).save(any(Matricula.class));
    }

    @Test
    void alunoSemCursoAssociadoNaoPodeMatricular() {
        when(usuarioService.buscarPorLogin("aluno.login")).thenReturn(aluno("aluno-1", null));

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(matriculaRepository, never()).save(any(Matricula.class));
    }

    @Test
    void rejeitaPeriodoFechadoOuDisciplinaLotada() {
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(periodo(false)));
        ResponseStatusException closed = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));
        assertEquals(HttpStatus.CONFLICT, closed.getStatusCode());

        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(periodo(true)));
        when(disciplinaRepository.findAllById(List.of("d-ob"))).thenReturn(List.of(disciplina("d-ob", "curso-1")));
        when(matriculaReferenceRepository.contarAtivas("d-ob", "sem-1")).thenReturn(60L);
        ResponseStatusException full = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));

        assertEquals(HttpStatus.CONFLICT, full.getStatusCode());
        verify(matriculaRepository, never()).save(any(Matricula.class));
    }

    @Test
    void naoPermiteMatricularEmOfertaProcessadaMesmoSePeriodoEstiverAberto() {
        when(disciplinaRepository.findAllById(List.of("d-ob")))
                .thenReturn(List.of(disciplina("d-ob", "curso-1")));
        when(ofertaSemestreRepository.existsBySemestreIdAndDisciplinaId("sem-1", "d-ob"))
                .thenReturn(true);

        ResponseStatusException erro = assertThrows(
                ResponseStatusException.class,
                () -> service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob"))));

        assertEquals(HttpStatus.CONFLICT, erro.getStatusCode());
        verify(matriculaRepository, never()).save(any(Matricula.class));
    }

    @Test
    void reativaMatriculaCanceladaEUsaContagemQueDeixaVagaDisponivel() {
        Matricula cancelada = matricula("mat-existing", "d-ob", TipoMatricula.OBRIGATORIA);
        cancelada.setSituacao(SituacaoMatricula.CANCELADA);
        when(disciplinaRepository.findAllById(List.of("d-ob"))).thenReturn(List.of(disciplina("d-ob", "curso-1")));
        when(matriculaReferenceRepository.contarAtivas("d-ob", "sem-1")).thenReturn(59L);
        when(matriculaRepository.findByAlunoIdAndDisciplinaIdAndSemestreId("aluno-1", "d-ob", "sem-1"))
                .thenReturn(Optional.of(cancelada));

        var responses = service.matricular("aluno.login", "sem-1", new MatriculaRequest(List.of("d-ob")));

        assertEquals(1, responses.size());
        assertEquals("mat-existing", responses.getFirst().id());
        assertEquals(SituacaoMatricula.ATIVA, responses.getFirst().situacao());
        verify(matriculaRepository).save(cancelada);
    }

    @Test
    void cancelamentoPreservaRegistroLiberaVagaERejeitaMatriculaDeOutroAluno() {
        Matricula propria = matricula("mat-own", "d-ob", TipoMatricula.OBRIGATORIA);
        when(matriculaRepository.findById("mat-own")).thenReturn(Optional.of(propria));
        when(disciplinaRepository.findById("d-ob")).thenReturn(Optional.of(disciplina("d-ob", "curso-1")));

        var cancelled = service.cancelar("aluno.login", "mat-own");
        assertEquals(SituacaoMatricula.CANCELADA, cancelled.situacao());
        assertEquals("mat-own", cancelled.id());
        verify(matriculaRepository).save(propria);

        Matricula alheia = matricula("mat-other", "d-ob", TipoMatricula.OBRIGATORIA);
        alheia.setAlunoId("aluno-2");
        when(matriculaRepository.findById("mat-other")).thenReturn(Optional.of(alheia));
        ResponseStatusException forbidden =
                assertThrows(ResponseStatusException.class, () -> service.cancelar("aluno.login", "mat-other"));
        assertEquals(HttpStatus.FORBIDDEN, forbidden.getStatusCode());
        verify(matriculaRepository, never()).save(alheia);

        when(matriculaRepository.findById("mat-own")).thenReturn(Optional.of(propria));
        ResponseStatusException alreadyCancelled =
                assertThrows(ResponseStatusException.class, () -> service.cancelar("aluno.login", "mat-own"));
        assertEquals(HttpStatus.CONFLICT, alreadyCancelled.getStatusCode());
    }

    private Usuario aluno(String id, String cursoId) {
        Usuario aluno = new Usuario(id, "aluno.login", "Aluno", "aluno@example.test", Papel.ALUNO, "hash");
        aluno.setCursoId(cursoId);
        return aluno;
    }

    private Semestre semestre() {
        return new Semestre("sem-1", 2026, 1, List.of("d-ob", "d-op"));
    }

    private PeriodoMatricula periodo(boolean aberto) {
        return new PeriodoMatricula(
                "periodo-1", "sem-1", LocalDate.now(), LocalDate.now(), aberto);
    }

    private Disciplina disciplina(String id, String cursoId) {
        return new Disciplina(id, id, "Nome " + id, 4, cursoId);
    }

    private Matricula matricula(String id, String disciplinaId, TipoMatricula tipo) {
        return new Matricula(id, "aluno-1", disciplinaId, "sem-1", tipo, SituacaoMatricula.ATIVA);
    }
}
