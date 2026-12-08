package com.sistemadematriculas.backend;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.sistemadematriculas.backend.cobranca.enums.EstadoEventoCobranca;
import com.sistemadematriculas.backend.cobranca.model.EventoCobranca;
import com.sistemadematriculas.backend.cobranca.service.RestClientBillingClient;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class RestClientBillingClientTests {

    @Test
    void enviaPayloadIdempotenciaEBearerParaUrlConfigurada() {
        String url = "https://billing.test/api/enrollments";
        String eventId = "event-stable-id";
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        server.expect(requestTo(url))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Idempotency-Key", eventId))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("""
                        {"alunoId":"aluno-1","semestreId":"sem-1","disciplinaIds":["disc-1","disc-2"]}
                        """))
                .andRespond(withSuccess());
        RestClientBillingClient client = new RestClientBillingClient(builder, url, "test-token");

        assertTrue(client.configurado());
        client.enviar(new EventoCobranca(
                eventId,
                "aluno-1",
                "sem-1",
                List.of("disc-1", "disc-2"),
                EstadoEventoCobranca.PENDENTE,
                0,
                null,
                Instant.now(),
                Instant.now(),
                null));

        server.verify();
    }

    @Test
    void urlAusenteDesabilitaEntregaSemCriarDestinoAlternativo() {
        RestClientBillingClient client = new RestClientBillingClient(RestClient.builder(), "", "");

        assertFalse(client.configurado());
    }
}
