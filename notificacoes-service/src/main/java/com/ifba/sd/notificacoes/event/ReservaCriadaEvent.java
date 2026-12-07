package com.ifba.sd.notificacoes.event;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public record ReservaCriadaEvent(
        UUID reservaId,
        UUID salaId,
        LocalDate dataReserva,
        LocalTime horaInicio,
        LocalTime horaFim,
        int numeroPessoas,
        String nomeCliente
) {
}
