package com.ifba.sd.recursos.sala.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record SalaRequest(
        @NotBlank(message = "Nome da sala nao pode ser em branco")
        String nome,

        @Positive(message = "Capacidade da sala deve ser um numero positivo")
        int capacidade,

        @NotBlank(message = "Localizacao da sala nao pode ser em branco")
        String localizacao
) {
}
