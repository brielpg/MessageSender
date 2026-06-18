package br.com.message_sender.infrastructure.providers;

public record MessageSenderDTO(
    String messageId,
    String to,
    String subject,
    String body
) {
}
