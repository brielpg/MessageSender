package br.com.message_sender.domain.model;

import br.com.message_sender.domain.enums.ProviderType;
import java.util.Map;

public record ProviderConfig(
    boolean enabled,
    ProviderType type,
    Map<String, String> config
) {
}
