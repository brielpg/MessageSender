package br.com.message_sender.application.dtos;

import br.com.message_sender.domain.enums.ChannelType;
import br.com.message_sender.domain.model.Client;
import br.com.message_sender.domain.model.ProviderConfig;
import java.time.Instant;
import java.util.Map;

public record ClientResponse(
    String clientId,
    String name,
    Map<ChannelType, ProviderConfig> providers,
    Instant createdAt,
    Instant updatedAt
) {
    public static ClientResponse from(Client client) {
        return new ClientResponse(
            client.getClientId(),
            client.getName(),
            client.getProviders(),
            client.getCreatedAt(),
            client.getUpdatedAt()
        );
    }
}
