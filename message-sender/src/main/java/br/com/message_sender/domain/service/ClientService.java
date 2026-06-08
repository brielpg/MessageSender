package br.com.message_sender.domain.service;

import br.com.message_sender.consumer.dto.RegisterClientDTO;
import br.com.message_sender.domain.enums.ChannelType;
import br.com.message_sender.domain.model.Client;
import br.com.message_sender.domain.model.ProviderConfig;
import br.com.message_sender.domain.repository.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public void register(RegisterClientDTO dto) {
        var providers = convertProviders(dto.providers());
        var client = repository.findById(dto.clientId())
                .map(existing -> {
                    log.info("[ClientId: {}] Updating existing client", dto.clientId());
                    existing.update(dto.name(), providers);
                    return existing;
                })
                .orElseGet(() -> {
                    log.info("[ClientId: {}] Creating new client", dto.clientId());
                    return new Client(dto.clientId(), dto.name(), providers);
                });
        repository.save(client);
    }

    private Map<ChannelType, ProviderConfig> convertProviders(Map<String, ProviderConfig> raw) {
        return raw.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> ChannelType.valueOf(entry.getKey().toUpperCase()),
                        Map.Entry::getValue
                ));
    }
}
