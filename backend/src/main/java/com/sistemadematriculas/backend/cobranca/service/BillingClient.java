package com.sistemadematriculas.backend.cobranca.service;

import com.sistemadematriculas.backend.cobranca.model.EventoCobranca;

public interface BillingClient {

    boolean configurado();

    void enviar(EventoCobranca evento);
}
