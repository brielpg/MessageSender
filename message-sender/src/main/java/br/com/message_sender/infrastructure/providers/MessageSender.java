package br.com.message_sender.infrastructure.providers;

public interface MessageSender {

    void send(MessageSenderDTO message);
}
