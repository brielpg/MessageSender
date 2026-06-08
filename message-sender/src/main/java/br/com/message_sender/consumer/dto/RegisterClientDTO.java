package br.com.message_sender.consumer.dto;

import br.com.message_sender.domain.model.ProviderConfig;
import java.util.Map;

public record RegisterClientDTO(
    String clientId,
    String name,
    Map<String, ProviderConfig> providers
) {
}
