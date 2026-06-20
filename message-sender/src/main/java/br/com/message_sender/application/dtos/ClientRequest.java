package br.com.message_sender.application.dtos;

import br.com.message_sender.domain.model.ProviderConfig;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Map;

public record ClientRequest(
    @NotBlank String clientId,
    @NotBlank String name,
    @NotNull Map<String, ProviderConfig> providers
) {
}
