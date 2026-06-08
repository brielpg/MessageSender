package br.com.message_sender.domain.exception;

import br.com.message_sender.domain.enums.ChannelType;

public class ProviderNotFoundException extends RuntimeException {

    public ProviderNotFoundException(String clientId, ChannelType channel) {
        super("Provider not found for client=" + clientId + " on channel=" + channel);
    }
}
