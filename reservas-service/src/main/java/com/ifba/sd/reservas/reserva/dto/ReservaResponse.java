package com.ifba.sd.reservas.reserva.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public record ReservaResponse(
        UUID reservaId,
        UUID salaId,
        LocalDate dataReserva,
        LocalTime horaInicio,
        LocalTime horaFim,
        int numeroPessoas,
        String nomeCliente,
        String contatoCliente,
        UUID criadorId,
        LocalDateTime checkIn,
        LocalDateTime checkOut
) {
}
