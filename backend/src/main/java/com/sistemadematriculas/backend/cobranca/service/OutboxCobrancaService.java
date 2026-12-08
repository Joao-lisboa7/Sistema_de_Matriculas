package com.sistemadematriculas.backend.cobranca.service;

import com.sistemadematriculas.backend.cobranca.enums.EstadoEventoCobranca;
import com.sistemadematriculas.backend.cobranca.model.EventoCobranca;
import com.sistemadematriculas.backend.cobranca.repository.EventoCobrancaRepository;
import com.sistemadematriculas.backend.matricula.enums.SituacaoMatricula;
import com.sistemadematriculas.backend.matricula.repository.MatriculaRepository;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

@Service
public class OutboxCobrancaService {

    private static final long BASE_BACKOFF_SECONDS = 30;
    private static final long MAX_BACKOFF_SECONDS = 3600;

    private final EventoCobrancaRepository eventoRepository;
    private final MatriculaRepository matriculaRepository;
    private final BillingClient billingClient;

    public OutboxCobrancaService(
            EventoCobrancaRepository eventoRepository,
            MatriculaRepository matriculaRepository,
            BillingClient billingClient) {
        this.eventoRepository = eventoRepository;
        this.matriculaRepository = matriculaRepository;
        this.billingClient = billingClient;
    }

    public EventoCobranca registrarInscricaoConcluida(String alunoId, String semestreId) {
        List<String> disciplinaIds = matriculaRepository.findByAlunoIdAndSemestreIdAndSituacao(
                        alunoId, semestreId, SituacaoMatricula.ATIVA)
                .stream()
                .map(matricula -> matricula.getDisciplinaId())
                .distinct()
                .sorted()
                .toList();
        Instant agora = Instant.now();
        EventoCobranca evento = new EventoCobranca(
                UUID.randomUUID().toString(),
                alunoId,
                semestreId,
                disciplinaIds,
                EstadoEventoCobranca.PENDENTE,
                0,
                null,
                agora,
                agora,
                null);
        EventoCobranca salvo = eventoRepository.save(evento);
        tentarEntregar(salvo, agora);
        return eventoRepository.save(salvo);
    }

    @Scheduled(fixedDelayString = "${app.billing.retry-poll-ms:30000}")
    public void tentarEntregarPendentes() {
        tentarEntregarPendentes(Instant.now());
    }

    public void tentarEntregarPendentes(Instant agora) {
        if (!billingClient.configurado()) {
            return;
        }
        List<EventoCobranca> pendentes =
                eventoRepository.findByEstadoAndProximaTentativaEmLessThanEqualOrderByCriadoEmAsc(
                        EstadoEventoCobranca.PENDENTE, agora);
        for (EventoCobranca evento : pendentes) {
            tentarEntregar(evento, agora);
            eventoRepository.save(evento);
        }
    }

    private void tentarEntregar(EventoCobranca evento, Instant agora) {
        if (!billingClient.configurado() || evento.getEstado() == EstadoEventoCobranca.ENVIADO) {
            return;
        }

        evento.setTentativas(evento.getTentativas() + 1);
        try {
            billingClient.enviar(evento);
            evento.setEstado(EstadoEventoCobranca.ENVIADO);
            evento.setUltimoErro(null);
            evento.setProximaTentativaEm(null);
            evento.setEnviadoEm(agora);
        } catch (RestClientResponseException exception) {
            evento.setUltimoErro("Resposta HTTP " + exception.getStatusCode().value() + ".");
            evento.setProximaTentativaEm(agora.plusSeconds(backoffSeconds(evento.getTentativas())));
        } catch (RestClientException exception) {
            evento.setUltimoErro("Falha de transporte (" + exception.getClass().getSimpleName() + ").");
            evento.setProximaTentativaEm(agora.plusSeconds(backoffSeconds(evento.getTentativas())));
        }
    }

    private long backoffSeconds(int tentativa) {
        long segundos = BASE_BACKOFF_SECONDS;
        for (int i = 1; i < tentativa && segundos < MAX_BACKOFF_SECONDS; i++) {
            segundos = Math.min(MAX_BACKOFF_SECONDS, segundos * 2);
        }
        return segundos;
    }
}
