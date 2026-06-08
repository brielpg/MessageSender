package br.com.message_sender.consumer.listener;

import br.com.message_sender.config.RabbitConfig;
import br.com.message_sender.consumer.dto.RegisterClientDTO;
import br.com.message_sender.domain.service.ClientService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ClientRegistrationListener {

    private final ClientService clientService;

    public ClientRegistrationListener(ClientService clientService) {
        this.clientService = clientService;
    }

    @RabbitListener(queues = RabbitConfig.CLIENT_QUEUE)
    public void listen(RegisterClientDTO dto) {
        clientService.register(dto);
    }
}
