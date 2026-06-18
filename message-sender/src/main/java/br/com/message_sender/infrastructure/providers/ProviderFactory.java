package br.com.message_sender.infrastructure.providers;

import br.com.message_sender.domain.enums.ChannelType;
import br.com.message_sender.domain.exception.ProviderNotFoundException;
import br.com.message_sender.domain.model.Client;
import br.com.message_sender.infrastructure.providers.email.SmtpEmailSender;
import br.com.message_sender.infrastructure.providers.sms.TwilioSmsSender;
import br.com.message_sender.infrastructure.providers.whatsapp.EvolutionApiSender;
import org.springframework.stereotype.Component;

@Component
public class ProviderFactory {

    public MessageSender create(ChannelType channel, Client client) {
        var config = client.getProviderForChannel(channel)
                .orElseThrow(() -> new ProviderNotFoundException(client.getClientId(), channel));

        if (!config.enabled()) {
            throw new ProviderNotFoundException(client.getClientId(), channel);
        }

        return switch (config.type()) {
            case SMTP -> new SmtpEmailSender(config.config());
            case EVOLUTION_API -> new EvolutionApiSender(config.config());
            case TWILIO -> new TwilioSmsSender(config.config());
        };
    }
}
