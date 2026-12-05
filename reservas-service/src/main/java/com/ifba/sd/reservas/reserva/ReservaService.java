package com.ifba.sd.reservas.reserva;

import com.ifba.sd.reservas.client.RecursosClient;
import com.ifba.sd.reservas.client.SalaDto;
import com.ifba.sd.reservas.config.ApiException;
import com.ifba.sd.reservas.event.ReservaCriadaEvent;
import com.ifba.sd.reservas.messaging.ReservaEventPublisher;
import com.ifba.sd.reservas.reserva.dto.ReservaRequest;
import com.ifba.sd.reservas.reserva.dto.ReservaResponse;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservaService {

    private final ReservaRepository reservaRepository;
    private final RecursosClient recursosClient;
    private final ReservaEventPublisher eventPublisher;

    @PersistenceContext
    private EntityManager entityManager;

    @Transactional
    public ReservaResponse registrar(ReservaRequest request, UUID salaId, UUID criadorId) {
        log.info("Registrando reserva para sala {} em {}", salaId, request.dataReserva());
        validarHorario(request);

        // Trava por sala e data para serializar tentativas concorrentes (R6).
        // Dois pedidos simultaneos para a mesma sala e data esperam nesta trava,
        // entao a verificacao de conflito abaixo nao pode ser vencida por uma corrida.
        bloquearSalaData(salaId, request.dataReserva());

        // Comunicacao sincrona com o servico Recursos (R2): confirma a sala e obtem capacidade.
        SalaDto sala = recursosClient.buscarSala(salaId);

        if (sala.capacidade() < request.numeroPessoas()) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Capacidade da sala (" + sala.capacidade() + ") menor que o numero de pessoas (" + request.numeroPessoas() + ")");
        }

        boolean conflito = reservaRepository
                .existsBySalaIdAndDataReservaAndHoraInicioLessThanEqualAndHoraFimGreaterThanEqual(
                        salaId, request.dataReserva(), request.horaFim(), request.horaInicio());
        if (conflito) {
            throw new ApiException(HttpStatus.CONFLICT,
                    "Conflito de reserva para o periodo solicitado");
        }

        Reserva reserva = Reserva.builder()
                .salaId(salaId)
                .dataReserva(request.dataReserva())
                .horaInicio(request.horaInicio())
                .horaFim(request.horaFim())
                .numeroPessoas(request.numeroPessoas())
                .nomeCliente(request.nomeCliente())
                .contatoCliente(request.contatoCliente())
                .criadorId(criadorId)
                .build();
        reservaRepository.save(reserva);
        log.info("Reserva {} criada para sala {}", reserva.getReservaId(), salaId);

        eventPublisher.publicarReservaCriada(new ReservaCriadaEvent(
                reserva.getReservaId(),
                reserva.getSalaId(),
                reserva.getDataReserva(),
                reserva.getHoraInicio(),
                reserva.getHoraFim(),
                reserva.getNumeroPessoas(),
                reserva.getNomeCliente()
        ));

        return toResponse(reserva);
    }

    public List<ReservaResponse> listar() {
        return reservaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<ReservaResponse> listarPorSala(UUID salaId) {
        return reservaRepository.findBySalaId(salaId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public void cancelar(UUID reservaId) {
        if (!reservaRepository.existsById(reservaId)) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Reserva nao encontrada com id: " + reservaId);
        }
        log.info("Cancelando reserva {}", reservaId);
        reservaRepository.deleteById(reservaId);
    }

    @Transactional
    public void checkIn(UUID reservaId) {
        Reserva reserva = buscar(reservaId);
        LocalDateTime agora = LocalDateTime.now();
        if (!reserva.getDataReserva().isEqual(agora.toLocalDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Check-in so pode ser realizado na data da reserva (" + reserva.getDataReserva() + ")");
        }
        if (agora.toLocalTime().isBefore(reserva.getHoraInicio())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Check-in so pode ser realizado a partir do horario agendado (" + reserva.getHoraInicio() + ")");
        }
        if (reserva.getCheckIn() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Check-in ja foi realizado para esta reserva");
        }
        reserva.setCheckIn(agora);
        reservaRepository.save(reserva);
        log.info("Check-in realizado para reserva {}", reservaId);
    }

    @Transactional
    public void checkOut(UUID reservaId) {
        Reserva reserva = buscar(reservaId);
        LocalDateTime agora = LocalDateTime.now();
        if (reserva.getCheckIn() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nao e possivel fazer check-out sem ter feito check-in");
        }
        if (reserva.getCheckOut() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Check-out ja foi realizado para esta reserva");
        }
        if (agora.isBefore(reserva.getCheckIn())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Check-out nao pode ser anterior ao check-in");
        }
        reserva.setCheckOut(agora);
        reservaRepository.save(reserva);
        log.info("Check-out realizado para reserva {}", reservaId);
    }

    private void bloquearSalaData(UUID salaId, LocalDate dataReserva) {
        int k1 = salaId.hashCode();
        int k2 = dataReserva.toString().hashCode();
        entityManager.createNativeQuery("SELECT pg_advisory_xact_lock(:k1, :k2)")
                .setParameter("k1", k1)
                .setParameter("k2", k2)
                .getSingleResult();
    }

    private void validarHorario(ReservaRequest request) {
        if (!request.horaFim().isAfter(request.horaInicio())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Hora de fim deve ser posterior a hora de inicio");
        }
    }

    private Reserva buscar(UUID reservaId) {
        return reservaRepository.findById(reservaId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Reserva nao encontrada com id: " + reservaId));
    }

    private ReservaResponse toResponse(Reserva r) {
        return new ReservaResponse(
                r.getReservaId(),
                r.getSalaId(),
                r.getDataReserva(),
                r.getHoraInicio(),
                r.getHoraFim(),
                r.getNumeroPessoas(),
                r.getNomeCliente(),
                r.getContatoCliente(),
                r.getCriadorId(),
                r.getCheckIn(),
                r.getCheckOut()
        );
    }
}
