package com.ifba.sd.notificacoes.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "reservas.exchange";
    public static final String QUEUE = "reservas.criada.queue";
    public static final String ROUTING_KEY = "reserva.criada";

    @Bean
    public TopicExchange reservasExchange() {
        return new TopicExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue reservaCriadaQueue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding reservaCriadaBinding(Queue reservaCriadaQueue, TopicExchange reservasExchange) {
        return BindingBuilder.bind(reservaCriadaQueue).to(reservasExchange).with(ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter(ObjectMapper objectMapper) {
        Jackson2JsonMessageConverter converter = new Jackson2JsonMessageConverter(objectMapper);
        // Ignora o nome de classe que o servico Reservas carimba na mensagem e
        // infere o tipo a partir da assinatura do listener (ReservaCriadaEvent deste servico).
        DefaultJackson2JavaTypeMapper typeMapper = new DefaultJackson2JavaTypeMapper();
        typeMapper.setTrustedPackages("*");
        typeMapper.setTypePrecedence(Jackson2JavaTypeMapper.TypePrecedence.INFERRED);
        converter.setJavaTypeMapper(typeMapper);
        return converter;
    }
}
