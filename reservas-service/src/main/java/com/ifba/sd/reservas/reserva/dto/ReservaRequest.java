package com.ifba.sd.reservas.reserva.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservaRequest(

        @NotNull(message = "Data de reserva e obrigatoria")
        @FutureOrPresent(message = "Data de reserva deve ser hoje ou uma data futura")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
        LocalDate dataReserva,

        @NotNull(message = "Hora de inicio e obrigatoria")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
        LocalTime horaInicio,

        @NotNull(message = "Hora de fim e obrigatoria")
        @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "HH:mm:ss")
        LocalTime horaFim,

        @Positive(message = "Numero de pessoas deve ser positivo")
        int numeroPessoas,

        String nomeCliente,

        String contatoCliente
) {
}
