package com.sistemadematriculas.backend.cobranca.service;

import com.sistemadematriculas.backend.cobranca.dto.InscricaoCobrancaPayload;
import com.sistemadematriculas.backend.cobranca.model.EventoCobranca;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class RestClientBillingClient implements BillingClient {

    private static final String IDEMPOTENCY_HEADER = "Idempotency-Key";

    private final RestClient.Builder restClientBuilder;
    private final String url;
    private final String token;

    public RestClientBillingClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.billing.api-url:}") String url,
            @Value("${app.billing.api-token:}") String token) {
        this.restClientBuilder = restClientBuilder;
        this.url = url;
        this.token = token;
    }

    @Override
    public boolean configurado() {
        return url != null && !url.isBlank();
    }

    @Override
    public void enviar(EventoCobranca evento) {
        if (!configurado()) {
            throw new IllegalStateException("URL de cobrança não configurada.");
        }

        RestClient.RequestBodySpec request = restClientBuilder.build()
                .post()
                .uri(url)
                .contentType(MediaType.APPLICATION_JSON)
                .header(IDEMPOTENCY_HEADER, evento.getId());
        if (token != null && !token.isBlank()) {
            request.headers(headers -> headers.setBearerAuth(token));
        }

        request.body(new InscricaoCobrancaPayload(
                        evento.getAlunoId(), evento.getSemestreId(), evento.getDisciplinaIds()))
                .retrieve()
                .toBodilessEntity();
    }
}
