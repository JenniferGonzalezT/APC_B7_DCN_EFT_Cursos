package com.duoc.inscripciones.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // =========================================================
    // DEFINICIÓN DE CONSTANTES
    // =========================================================
    public static final String COLA_PRINCIPAL = "inscripciones.cola.principal";
    public static final String COLA_ERRORES = "inscripciones.cola.errores";
    public static final String EXCHANGE = "cursos.exchange";
    public static final String ROUTING_KEY = "rutear.inscripcion";

    // =========================================================
    // CONFIGURACIÓN DE COLAS (Tolerancia a fallos DLQ)
    // =========================================================
    
    // Cola 2 (Dead Letter Queue): Recibe los mensajes que fallan
    @Bean
    public Queue colaErrores() {
        return new Queue(COLA_ERRORES, true);
    }

    // Cola 1 (Principal): Donde el BFF envía las inscripciones. Vinculada con la cola de errores
    @Bean
    public Queue colaPrincipal() {
        return QueueBuilder.durable(COLA_PRINCIPAL)
                .withArgument("x-dead-letter-exchange", "") // Usa el exchange por defecto para errores
                .withArgument("x-dead-letter-routing-key", COLA_ERRORES) // Ruteo automático en caso de falla
                .build();
    }

    // =========================================================
    // INTERCAMBIADOR Y RUTEO (Exchange & Binding)
    // =========================================================
    
    // Intercambiador Directo para enrutamiento exacto
    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }

    // Enlace entre la Cola 1 y el Exchange usando la Routing Key
    @Bean
    public Binding bindingPrincipal(Queue colaPrincipal, DirectExchange exchange) {
        return BindingBuilder.bind(colaPrincipal).to(exchange).with(ROUTING_KEY);
    }

    // =========================================================
    // CONVERSIÓN DE MENSAJES (Manejo de JSON)
    // =========================================================
    
    // Conversor automático de Objetos Java a JSON
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // Plantilla de Spring AMQP inyectada con el conversor JSON
    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        final RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
