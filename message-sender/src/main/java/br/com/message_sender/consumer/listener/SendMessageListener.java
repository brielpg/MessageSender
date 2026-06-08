package br.com.message_sender.consumer.listener;

import br.com.message_sender.config.RabbitConfig;
import br.com.message_sender.consumer.dto.SendMessageDTO;
import br.com.message_sender.domain.service.MessageOrchestrator;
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
        orchestrator.process(dto);
    }
}
