package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sistemadematriculas.backend.cobranca.enums.EstadoEventoCobranca;
import com.sistemadematriculas.backend.cobranca.model.EventoCobranca;
import com.sistemadematriculas.backend.cobranca.repository.EventoCobrancaRepository;
import com.sistemadematriculas.backend.cobranca.service.BillingClient;
import com.sistemadematriculas.backend.cobranca.service.OutboxCobrancaService;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.enums.TipoMatricula;
import com.sistemadematriculas.backend.matricula.model.Matricula;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

class OutboxCobrancaServiceTests {

    private EventoCobrancaRepository eventoRepository;
    private MatriculaRepository matriculaRepository;
    private BillingClient billingClient;
    private OutboxCobrancaService service;

    @BeforeEach
    void setUp() {
        eventoRepository = mock(EventoCobrancaRepository.class);
        matriculaRepository = mock(MatriculaRepository.class);
        billingClient = mock(BillingClient.class);
        service = new OutboxCobrancaService(eventoRepository, matriculaRepository, billingClient);
        when(matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                        "aluno-1", "sem-1", SituacaoMatricula.ATIVA))
                .thenReturn(List.of(
                        matricula("d-2"),
                        matricula("d-1"),
                        matricula("d-2")));
        when(eventoRepository.save(any(EventoCobranca.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void semUrlMantemSnapshotPendenteSemTentativaDeRede() {
        when(billingClient.configurado()).thenReturn(false);

        EventoCobranca evento = service.registrarInscricaoConcluida("aluno-1", "sem-1");

        assertEquals(List.of("d-1", "d-2"), evento.getDisciplinaIds());
        assertEquals(EstadoEventoCobranca.PENDENTE, evento.getEstado());
        assertEquals(0, evento.getTentativas());
        assertNull(evento.getUltimoErro());
        assertTrue(evento.getProximaTentativaEm() != null);
        verify(billingClient, never()).enviar(any());
    }

    @Test
    void falhaFicaPendenteEEntregaRetryUsaMesmoIdempotencyKey() {
        when(billingClient.configurado()).thenReturn(true);
        List<EventoCobranca> eventos = new ArrayList<>();
        when(eventoRepository.save(any(EventoCobranca.class))).thenAnswer(invocation -> {
            EventoCobranca evento = invocation.getArgument(0);
            if (eventos.stream().noneMatch(persistido -> persistido.getId().equals(evento.getId()))) {
                eventos.add(evento);
            }
            return evento;
        });
        when(eventoRepository.findByEstadoAndProximaTentativaEmLessThanEqualOrderByCriadoEmAsc(
                        eq(EstadoEventoCobranca.PENDENTE), any(Instant.class)))
                .thenAnswer(invocation -> {
                    Instant agora = invocation.getArgument(1);
                    return eventos.stream()
                            .filter(evento -> evento.getEstado() == EstadoEventoCobranca.PENDENTE)
                            .filter(evento -> !evento.getProximaTentativaEm().isAfter(agora))
                            .toList();
                });
        doAnswer(invocation -> {
                    throw new RestClientException("transport failure");
                })
                .doNothing()
                .when(billingClient)
                .enviar(any(EventoCobranca.class));

        EventoCobranca evento = service.registrarInscricaoConcluida("aluno-1", "sem-1");
        String eventId = evento.getId();
        Instant retryAt = evento.getProximaTentativaEm();
        assertEquals(EstadoEventoCobranca.PENDENTE, evento.getEstado());
        assertEquals(1, evento.getTentativas());
        assertTrue(evento.getUltimoErro().contains("RestClientException"));

        service.tentarEntregarPendentes(retryAt.minusSeconds(1));
        verify(billingClient, org.mockito.Mockito.times(1)).enviar(evento);
        assertEquals(EstadoEventoCobranca.PENDENTE, evento.getEstado());

        service.tentarEntregarPendentes(retryAt);
        assertEquals(EstadoEventoCobranca.ENVIADO, evento.getEstado());
        assertEquals(2, evento.getTentativas());
        assertEquals(eventId, evento.getId());
        assertNull(evento.getUltimoErro());
        assertNull(evento.getProximaTentativaEm());

        service.tentarEntregarPendentes(retryAt.plusSeconds(3600));
        verify(billingClient, org.mockito.Mockito.times(2)).enviar(evento);
        verify(eventoRepository, org.mockito.Mockito.times(3)).save(evento);
    }

    private Matricula matricula(String disciplinaId) {
        return new Matricula(
                null,
                "aluno-1",
                disciplinaId,
                "sem-1",
                TipoMatricula.OBRIGATORIA,
                SituacaoMatricula.ATIVA);
    }
}
