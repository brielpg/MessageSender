package br.com.message_sender.config;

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
    public static final String CLIENT_QUEUE = "message.client.queue";
    public static final String SEND_DLQ = "message.send.dlq";
    public static final String SEND_ROUTING_KEY = "message.send";
    public static final String CLIENT_ROUTING_KEY = "message.client.register";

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
    public Queue clientQueue() {
        return QueueBuilder.durable(CLIENT_QUEUE).build();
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
    public Binding clientBinding() {
        return BindingBuilder.bind(clientQueue())
                .to(messageExchange())
                .with(CLIENT_ROUTING_KEY);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
