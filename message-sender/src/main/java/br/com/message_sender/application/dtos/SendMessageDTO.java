package br.com.message_sender.application.dtos;

import br.com.message_sender.domain.enums.ChannelType;
import java.util.List;

public record SendMessageDTO(
    String messageId,
    String clientId,
    List<ChannelType> channels,
    String to,
    String subject,
    String body
) {
}
