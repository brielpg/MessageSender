package br.com.message_sender.infrastructure.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@EnableRabbit
@Configuration
public class RabbitConfig {

    public static final String EXCHANGE = "message.exchange";
    public static final String SEND_QUEUE = "message.send.queue";
    public static final String SEND_DLQ = "message.send.dlq";
    public static final String SEND_ROUTING_KEY = "message.send";

    @Bean
    public DirectExchange messageExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue sendQueue() {
        return QueueBuilder.durable(SEND_QUEUE)
                .deadLetterExchange(EXCHANGE)
                .deadLetterRoutingKey(SEND_DLQ)
                .build();
    }

    @Bean
    public Queue sendDlq() {
        return QueueBuilder.durable(SEND_DLQ).build();
    }

    @Bean
    public Binding sendBinding() {
        return BindingBuilder.bind(sendQueue())
                .to(messageExchange())
                .with(SEND_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
