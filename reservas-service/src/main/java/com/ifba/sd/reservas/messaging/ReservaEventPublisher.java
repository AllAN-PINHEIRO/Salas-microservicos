package com.ifba.sd.reservas.messaging;

import com.ifba.sd.reservas.event.ReservaCriadaEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ReservaEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publicarReservaCriada(ReservaCriadaEvent evento) {
        log.info("Publicando evento ReservaCriada para reserva {}", evento.reservaId());
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, RabbitConfig.ROUTING_KEY, evento);
    }
}
