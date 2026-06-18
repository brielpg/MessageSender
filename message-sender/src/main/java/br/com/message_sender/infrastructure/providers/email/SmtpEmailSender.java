package br.com.message_sender.infrastructure.providers.email;

import br.com.message_sender.domain.exception.MessageSendException;
import br.com.message_sender.infrastructure.providers.MessageSender;
import br.com.message_sender.infrastructure.providers.MessageSenderDTO;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.mail.javamail.MimeMessageHelper;

import java.util.Map;
import java.util.Properties;

public class SmtpEmailSender implements MessageSender {

    private final JavaMailSenderImpl mailSender;
    private final String from;
    private static final String defaultSmtpPort = "587";

    public SmtpEmailSender(Map<String, String> config) {
        this.mailSender = new JavaMailSenderImpl();

        mailSender.setHost(config.get("host"));
        mailSender.setPort(Integer.parseInt(config.getOrDefault("port", defaultSmtpPort)));
        mailSender.setUsername(config.get("username"));
        mailSender.setPassword(config.get("password"));

        var props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        mailSender.setJavaMailProperties(props);

        this.from = config.get("username");
    }

    @Override
    public void send(MessageSenderDTO message) {
        try {
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "UTF-8");

            helper.setTo(message.to());
            helper.setSubject(message.subject());
            helper.setText(message.body(), false);
            helper.setFrom(from);

            mailSender.send(mimeMessage);
        } catch (Exception e) {
            throw new MessageSendException(message.messageId(), e);
        }
    }
}
