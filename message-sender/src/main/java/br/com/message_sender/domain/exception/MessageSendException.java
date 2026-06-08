package br.com.message_sender.domain.exception;

import br.com.message_sender.domain.enums.ChannelType;

public class MessageSendException extends RuntimeException {

    public MessageSendException(ChannelType channel, String messageId, Throwable cause) {
        super("Failed to send message=" + messageId + " on channel=" + channel, cause);
    }
}
