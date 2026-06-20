package br.com.message_sender.application.dtos;

import br.com.message_sender.domain.enums.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record SendMessageDTO(
    @NotBlank String clientId,
    @NotNull @NotEmpty List<ChannelType> channels,
    @NotBlank String to,
    String subject,
    @NotBlank String body
) {
}
