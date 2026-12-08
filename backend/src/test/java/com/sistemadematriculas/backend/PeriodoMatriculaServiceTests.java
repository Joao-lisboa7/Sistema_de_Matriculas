package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.periodo.dto.AtualizarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.dto.CriarPeriodoMatriculaRequest;
import com.sistemadematriculas.backend.periodo.model.PeriodoMatricula;
import com.sistemadematriculas.backend.periodo.repository.PeriodoMatriculaRepository;
import com.sistemadematriculas.backend.periodo.service.PeriodoMatriculaService;
import com.sistemadematriculas.backend.matricula.service.ProcessamentoFimPeriodoService;
import com.sistemadematriculas.backend.semestre.repository.SemestreRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class PeriodoMatriculaServiceTests {

    private PeriodoMatriculaRepository periodoRepository;
    private SemestreRepository semestreRepository;
    private ProcessamentoFimPeriodoService processamentoService;
    private PeriodoMatriculaService service;

    @BeforeEach
    void setUp() {
        periodoRepository = mock(PeriodoMatriculaRepository.class);
        semestreRepository = mock(SemestreRepository.class);
        processamentoService = mock(ProcessamentoFimPeriodoService.class);
        service = new PeriodoMatriculaService(periodoRepository, semestreRepository, processamentoService);
    }

    @Test
    void criaPeriodoFechadoQuandoSemestreExiste() {
        when(semestreRepository.existsById("sem-1")).thenReturn(true);
        when(periodoRepository.existsBySemestreId("sem-1")).thenReturn(false);
        when(periodoRepository.save(any(PeriodoMatricula.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.criar(new CriarPeriodoMatriculaRequest(
                "sem-1", LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-10")));

        assertFalse(response.aberto());
        assertEquals(LocalDate.parse("2026-03-01"), response.dataInicio());
        assertEquals(LocalDate.parse("2026-03-10"), response.dataFim());
    }

    @Test
    void rejeitaIntervaloInvertidoESemestreComPeriodoExistente() {
        when(semestreRepository.existsById("sem-1")).thenReturn(true);
        var dataInicio = LocalDate.parse("2026-03-11");
        var dataFim = LocalDate.parse("2026-03-10");

        var invalidDate = assertThrows(
                ResponseStatusException.class,
                () -> service.criar(new CriarPeriodoMatriculaRequest("sem-1", dataInicio, dataFim)));
        assertEquals(HttpStatus.BAD_REQUEST, invalidDate.getStatusCode());

        when(periodoRepository.existsBySemestreId("sem-1")).thenReturn(true);
        var duplicate = assertThrows(
                ResponseStatusException.class,
                () -> service.criar(new CriarPeriodoMatriculaRequest("sem-1", dataFim, dataInicio)));
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());
        verify(periodoRepository, never()).save(any());
    }

    @Test
    void trataDuplicidadeConcorrenteEPeriodoSemestreInexistente() {
        var inicio = LocalDate.parse("2026-03-01");
        var fim = LocalDate.parse("2026-03-10");
        var request = new CriarPeriodoMatriculaRequest("sem-1", inicio, fim);
        when(semestreRepository.existsById("sem-1")).thenReturn(true);
        when(periodoRepository.existsBySemestreId("sem-1")).thenReturn(false);
        when(periodoRepository.save(any(PeriodoMatricula.class)))
                .thenThrow(new DuplicateKeyException("duplicate"));

        var duplicate = assertThrows(ResponseStatusException.class, () -> service.criar(request));
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());

        when(semestreRepository.existsById("sem-missing")).thenReturn(false);
        var notFound = assertThrows(
                ResponseStatusException.class,
                () -> service.criar(new CriarPeriodoMatriculaRequest("sem-missing", inicio, fim)));
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
    }

    @Test
    void estadoAbertoEIntervaloIncluemAsDuasDatasLimite() {
        PeriodoMatricula periodo = new PeriodoMatricula(
                "periodo-1",
                "sem-1",
                LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-10"),
                true);
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(periodo));

        assertTrue(service.estaAbertoNoIntervalo("sem-1", LocalDate.parse("2026-03-01")));
        assertTrue(service.estaAbertoNoIntervalo("sem-1", LocalDate.parse("2026-03-10")));
        assertFalse(service.estaAbertoNoIntervalo("sem-1", LocalDate.parse("2026-02-28")));
        assertFalse(service.estaAbertoNoIntervalo("sem-1", LocalDate.parse("2026-03-11")));

        periodo.setAberto(false);
        assertFalse(service.estaAbertoNoIntervalo("sem-1", LocalDate.parse("2026-03-05")));
    }

    @Test
    void verificaPeriodoAbertoParaDataAtual() {
        LocalDate hoje = LocalDate.now();
        PeriodoMatricula periodo = new PeriodoMatricula("periodo-1", "sem-1", hoje, hoje, true);
        when(periodoRepository.findBySemestreId("sem-1")).thenReturn(Optional.of(periodo));

        assertTrue(service.estaAberto("sem-1"));
    }

    @Test
    void permiteEditarSomenteFechadoEAoEncerrarProcessaAntesDoFechamento() {
        PeriodoMatricula periodo = new PeriodoMatricula(
                "periodo-1",
                "sem-1",
                LocalDate.parse("2026-03-01"),
                LocalDate.parse("2026-03-10"),
                false);
        when(periodoRepository.findById("periodo-1")).thenReturn(Optional.of(periodo));
        when(periodoRepository.save(any(PeriodoMatricula.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var updated = service.atualizar("periodo-1", new AtualizarPeriodoMatriculaRequest(
                LocalDate.parse("2026-03-02"), LocalDate.parse("2026-03-12")));
        assertEquals(LocalDate.parse("2026-03-02"), updated.dataInicio());
        assertTrue(service.abrir("periodo-1").aberto());

        var openConflict = assertThrows(
                ResponseStatusException.class,
                () -> service.atualizar("periodo-1", new AtualizarPeriodoMatriculaRequest(
                        LocalDate.parse("2026-03-01"), LocalDate.parse("2026-03-12"))));
        assertEquals(HttpStatus.CONFLICT, openConflict.getStatusCode());

        assertFalse(service.encerrar("periodo-1").aberto());
        var ordem = inOrder(processamentoService, periodoRepository);
        ordem.verify(processamentoService).processar("sem-1");
        ordem.verify(periodoRepository).save(periodo);
        var closedConflict =
                assertThrows(ResponseStatusException.class, () -> service.encerrar("periodo-1"));
        assertEquals(HttpStatus.CONFLICT, closedConflict.getStatusCode());
    }

    @Test
    void naoFechaPeriodoSeProcessamentoFalharEPodeSerReexecutado() {
        PeriodoMatricula periodo = new PeriodoMatricula(
                "periodo-1",
                "sem-1",
                LocalDate.now(),
                LocalDate.now(),
                true);
        when(periodoRepository.findById("periodo-1")).thenReturn(Optional.of(periodo));
        doThrow(new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Falha de processamento"))
                .when(processamentoService).processar("sem-1");

        assertThrows(ResponseStatusException.class, () -> service.encerrar("periodo-1"));

        assertTrue(periodo.isAberto());
        verify(periodoRepository, never()).save(any(PeriodoMatricula.class));
    }
}
