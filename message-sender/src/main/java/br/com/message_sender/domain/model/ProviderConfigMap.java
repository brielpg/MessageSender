package br.com.message_sender.domain.model;

import br.com.message_sender.domain.enums.ChannelType;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class ProviderConfigMap {

    private Map<ChannelType, ProviderConfig> providers;

    protected ProviderConfigMap() {
        this.providers = new HashMap<>();
    }

    public ProviderConfigMap(Map<ChannelType, ProviderConfig> providers) {
        this.providers = new HashMap<>(providers);
    }

    public Optional<ProviderConfig> getByChannel(ChannelType channel) {
        return Optional.ofNullable(providers.get(channel));
    }

    public boolean hasChannel(ChannelType channel) {
        return providers.containsKey(channel);
    }

    public Set<ChannelType> channels() {
        return Collections.unmodifiableSet(providers.keySet());
    }

    public Map<ChannelType, ProviderConfig> asMap() {
        return Collections.unmodifiableMap(providers);
    }
}
