package br.com.message_sender.infrastructure.providers;

import java.util.UUID;

public record MessageSenderDTO(
    String messageId,
    String to,
    String subject,
    String body
) {

    public static MessageSenderDTO from(String to, String subject, String body) {
        return new MessageSenderDTO(UUID.randomUUID().toString(), to, subject, body);
    }

}
