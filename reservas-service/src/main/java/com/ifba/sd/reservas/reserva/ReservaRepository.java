package com.ifba.sd.reservas.reserva;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {

    boolean existsBySalaIdAndDataReservaAndHoraInicioLessThanEqualAndHoraFimGreaterThanEqual(
            UUID salaId, LocalDate dataReserva, LocalTime horaFim, LocalTime horaInicio);

    List<Reserva> findBySalaId(UUID salaId);
}
