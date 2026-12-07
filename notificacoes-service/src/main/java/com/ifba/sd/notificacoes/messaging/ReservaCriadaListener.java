package com.ifba.sd.notificacoes.messaging;

import com.ifba.sd.notificacoes.event.ReservaCriadaEvent;
import com.ifba.sd.notificacoes.notificacao.Notificacao;
import com.ifba.sd.notificacoes.notificacao.NotificacaoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservaCriadaListener {

    private final NotificacaoRepository notificacaoRepository;

    @RabbitListener(queues = RabbitConfig.QUEUE)
    public void aoReceberReservaCriada(ReservaCriadaEvent evento) {
        log.info("Evento ReservaCriada recebido para reserva {}", evento.reservaId());

        String mensagem = montarMensagem(evento);
        Notificacao notificacao = Notificacao.builder()
                .tipo("RESERVA_CRIADA")
                .reservaId(evento.reservaId())
                .salaId(evento.salaId())
                .mensagem(mensagem)
                .criadaEm(LocalDateTime.now())
                .build();
        notificacaoRepository.save(notificacao);

        log.info("Notificacao registrada: {}", mensagem);
    }

    private String montarMensagem(ReservaCriadaEvent evento) {
        String cliente = evento.nomeCliente() != null ? " por " + evento.nomeCliente() : "";
        return "Reserva " + evento.reservaId()
                + " confirmada para a sala " + evento.salaId()
                + " em " + evento.dataReserva()
                + " das " + evento.horaInicio() + " as " + evento.horaFim()
                + cliente;
    }
}
