package br.com.message_sender.application.dtos;

import br.com.message_sender.domain.model.ProviderConfig;
import java.util.Map;

public record ClientRequest(
    String clientId,
    String name,
    Map<String, ProviderConfig> providers
) {
}
