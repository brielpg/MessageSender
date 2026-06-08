package br.com.message_sender.domain.exception;

public class MessageSendException extends RuntimeException {

    public MessageSendException(String messageId, Throwable cause) {
        super(String.format("[%s] Failed to send message: %s", messageId, cause.getMessage()), cause);
    }
}
