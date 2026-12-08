package com.sistemadematriculas.backend.cobranca.repository;

import com.sistemadematriculas.backend.cobranca.enums.EstadoEventoCobranca;
import com.sistemadematriculas.backend.cobranca.model.EventoCobranca;
import java.time.Instant;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface EventoCobrancaRepository extends MongoRepository<EventoCobranca, String> {

    List<EventoCobranca> findByEstadoAndProximaTentativaEmLessThanEqualOrderByCriadoEmAsc(
            EstadoEventoCobranca estado, Instant agora);
}
