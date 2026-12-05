package com.ifba.sd.reservas.client;

import com.ifba.sd.reservas.config.ApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Slf4j
@Component
public class RecursosClient {

    private static final int MAX_TENTATIVAS = 2;

    private final RestClient recursosRestClient;

    public RecursosClient(RestClient recursosRestClient) {
        this.recursosRestClient = recursosRestClient;
    }

    public SalaDto buscarSala(UUID salaId) {
        log.info("Consultando sala {} no servico de Recursos", salaId);
        int tentativa = 0;
        while (true) {
            tentativa++;
            try {
                return recursosRestClient.get()
                        .uri("/v1/salas/{id}", salaId)
                        .retrieve()
                        .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                            if (response.getStatusCode().value() == 404) {
                                throw new ApiException(HttpStatus.NOT_FOUND,
                                        "Sala nao encontrada no servico de Recursos: " + salaId);
                            }
                            throw new ApiException(HttpStatus.BAD_REQUEST,
                                    "Requisicao invalida ao servico de Recursos");
                        })
                        .body(SalaDto.class);
            } catch (ResourceAccessException e) {
                // Falha de conexao ou timeout: tenta de novo antes de degradar.
                if (tentativa >= MAX_TENTATIVAS) {
                    log.error("Servico de Recursos indisponivel apos {} tentativas: {}", tentativa, e.getMessage());
                    throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
                            "Servico de Recursos indisponivel no momento. Tente novamente mais tarde.");
                }
                log.warn("Falha ao consultar Recursos (tentativa {}/{}), tentando de novo: {}",
                        tentativa, MAX_TENTATIVAS, e.getMessage());
            }
        }
    }
}
