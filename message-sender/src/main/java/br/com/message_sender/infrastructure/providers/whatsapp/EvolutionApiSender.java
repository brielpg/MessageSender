package br.com.message_sender.infrastructure.providers.whatsapp;

import br.com.message_sender.domain.exception.MessageSendException;
import br.com.message_sender.infrastructure.providers.MessageSender;
import br.com.message_sender.infrastructure.providers.MessageSenderDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

public class EvolutionApiSender implements MessageSender {

    private final String baseUrl;
    private final String apiKey;
    private final String instanceName;
    private final HttpClient httpClient;

    public EvolutionApiSender(Map<String, String> config) {
        this.baseUrl = config.get("baseUrl");
        this.apiKey = config.get("apiKey");
        this.instanceName = config.get("instanceName");
        this.httpClient = HttpClient.newHttpClient();
    }

    @Override
    public void send(MessageSenderDTO message) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            String json = mapper.writeValueAsString(Map.of(
                    "number", message.to(),
                    "text", message.body()
            ));

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl + "/message/sendText/" + instanceName))
                    .header("Content-Type", "application/json")
                    .header("apikey", apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() >= 400) {
                throw new RuntimeException("EvolutionAPI returned status " + response.statusCode());
            }
        } catch (Exception e) {
            throw new MessageSendException(message.messageId(), e);
        }
    }
}
