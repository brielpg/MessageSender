package br.com.message_sender.application.services;

import br.com.message_sender.application.dtos.SendMessageDTO;
import br.com.message_sender.domain.enums.ChannelType;
import br.com.message_sender.domain.exception.MessageSendException;
import br.com.message_sender.infrastructure.repositories.ClientRepository;
import br.com.message_sender.infrastructure.providers.MessageSender;
import br.com.message_sender.infrastructure.providers.MessageSenderDTO;
import br.com.message_sender.infrastructure.providers.ProviderFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class MessageOrchestrator {

    private static final Logger log = LoggerFactory.getLogger(MessageOrchestrator.class);

    private final ClientRepository clientRepository;
    private final ProviderFactory providerFactory;

    public MessageOrchestrator(ClientRepository clientRepository, ProviderFactory providerFactory) {
        this.clientRepository = clientRepository;
        this.providerFactory = providerFactory;
    }

    public void process(SendMessageDTO dto) {
        var client = clientRepository.findById(dto.clientId())
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + dto.clientId()));

        for (ChannelType channel : dto.channels()) {
            MessageSender sender = providerFactory.create(channel, client);
            MessageSenderDTO message = new MessageSenderDTO(dto.messageId(), dto.to(), dto.subject(), dto.body());
            sendWithRetry(sender, message, channel);
        }
    }

    private void sendWithRetry(MessageSender sender, MessageSenderDTO message, ChannelType channel) {
        try {
            sender.send(message);
            log.info("[MessageId: {}] Message sent successfully channel: {}", message.messageId(), channel);
        } catch (MessageSendException e) {
            log.warn("[MessageId: {}] First attempt failed channel {}, retrying...", message.messageId(), channel);
            try {
                sender.send(message);
                log.info("[MessageId: {}] Message sent on retry channel: {}", message.messageId(), channel);
            } catch (MessageSendException e2) {
                log.error("[MessageId: {}] Second attempt failed channel: {}, moving to DLQ", message.messageId(), channel);
                throw e2;
            }
        }
    }
}
