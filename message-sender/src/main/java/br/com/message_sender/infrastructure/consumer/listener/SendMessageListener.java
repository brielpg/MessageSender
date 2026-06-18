package br.com.message_sender.infrastructure.consumer.listener;

import br.com.message_sender.infrastructure.config.RabbitConfig;
import br.com.message_sender.application.dtos.SendMessageDTO;
import br.com.message_sender.application.services.MessageOrchestrator;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class SendMessageListener {

    private final MessageOrchestrator orchestrator;

    public SendMessageListener(MessageOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @RabbitListener(queues = RabbitConfig.SEND_QUEUE)
    public void listen(SendMessageDTO dto) {
        try {
            orchestrator.process(dto);
        } catch (Exception e) {
            throw new AmqpRejectAndDontRequeueException("Send failed, routing to DLQ", e);
        }
    }
}
