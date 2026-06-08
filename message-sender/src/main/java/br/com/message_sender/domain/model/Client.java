package br.com.message_sender.domain.model;

import br.com.message_sender.domain.enums.ChannelType;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Document(collection = "clients")
public class Client {

    @Id
    private String clientId;
    private String name;
    private Map<ChannelType, ProviderConfig> providers;
    private Instant createdAt;
    private Instant updatedAt;

    protected Client() {
    }

    public Client(String clientId, String name, Map<ChannelType, ProviderConfig> providers) {
        this.clientId = clientId;
        this.name = name;
        this.providers = providers;
        var now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    public String getClientId() {
        return clientId;
    }

    public String getName() {
        return name;
    }

    public Map<ChannelType, ProviderConfig> getProviders() {
        return providers;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Optional<ProviderConfig> getProviderForChannel(ChannelType channel) {
        return Optional.ofNullable(providers.get(channel));
    }

    public void update(String name, Map<ChannelType, ProviderConfig> providers) {
        this.name = name;
        this.providers = providers;
        this.updatedAt = Instant.now();
    }
}
