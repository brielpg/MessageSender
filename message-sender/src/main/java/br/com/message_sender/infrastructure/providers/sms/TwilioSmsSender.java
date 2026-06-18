package br.com.message_sender.infrastructure.providers.sms;

import br.com.message_sender.domain.exception.MessageSendException;
import br.com.message_sender.infrastructure.providers.MessageSender;
import br.com.message_sender.infrastructure.providers.MessageSenderDTO;
import com.twilio.Twilio;
import com.twilio.rest.api.v2010.account.Message;
import com.twilio.type.PhoneNumber;
import java.util.Map;

public class TwilioSmsSender implements MessageSender {

    private final String fromNumber;

    public TwilioSmsSender(Map<String, String> config) {
        Twilio.init(config.get("accountSid"), config.get("authToken"));
        this.fromNumber = config.get("fromNumber");
    }

    @Override
    public void send(MessageSenderDTO message) {
        try {
            Message.creator(
                    new PhoneNumber(message.to()),
                    new PhoneNumber(fromNumber),
                    message.body()
            ).create();
        } catch (Exception e) {
            throw new MessageSendException(message.messageId(), e);
        }
    }
}
