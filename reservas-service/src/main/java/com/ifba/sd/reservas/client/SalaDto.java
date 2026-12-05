package com.ifba.sd.reservas.client;

import java.util.UUID;

public record SalaDto(
        UUID idSala,
        String nome,
        int capacidade,
        String localizacao,
        boolean ativo
) {
}
