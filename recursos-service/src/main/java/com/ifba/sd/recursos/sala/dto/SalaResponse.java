package com.ifba.sd.recursos.sala.dto;

import java.util.UUID;

public record SalaResponse(
        UUID idSala,
        String nome,
        int capacidade,
        String localizacao,
        boolean ativo
) {
}
