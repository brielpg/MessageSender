package br.com.message_sender.provider;

public record MessageSenderDTO(
    String messageId,
    String to,
    String subject,
    String body
) {
}
