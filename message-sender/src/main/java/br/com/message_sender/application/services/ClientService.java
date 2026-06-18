package br.com.message_sender.application.services;

import br.com.message_sender.domain.enums.ChannelType;
import br.com.message_sender.domain.model.Client;
import br.com.message_sender.domain.model.ProviderConfig;
import br.com.message_sender.infrastructure.repositories.ClientRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ClientService {

    private static final Logger log = LoggerFactory.getLogger(ClientService.class);

    private final ClientRepository repository;

    public ClientService(ClientRepository repository) {
        this.repository = repository;
    }

    public Client register(String clientId, String name, Map<String, ProviderConfig> rawProviders) {
        Map<ChannelType, ProviderConfig> providers = convertProviders(rawProviders);
        Client client = new Client(clientId, name, providers);
        log.info("[ClientId: {}] Creating new client", clientId);
        return repository.save(client);
    }

    public Client update(String clientId, String name, Map<String, ProviderConfig> rawProviders) {
        Map<ChannelType, ProviderConfig> providers = convertProviders(rawProviders);
        return repository.findById(clientId)
                .map(existing -> {
                    log.info("[ClientId: {}] Updating existing client", clientId);
                    existing.update(name, providers);
                    return repository.save(existing);
                })
                .orElseThrow(() -> new IllegalArgumentException("Client not found: " + clientId));
    }

    public Optional<Client> findById(String clientId) {
        return repository.findById(clientId);
    }

    public List<Client> listAll() {
        return repository.findAll();
    }

    public void delete(String clientId) {
        repository.deleteById(clientId);
    }

    private Map<ChannelType, ProviderConfig> convertProviders(Map<String, ProviderConfig> raw) {
        return raw.entrySet().stream()
                .collect(Collectors.toMap(
                        entry -> ChannelType.valueOf(entry.getKey().toUpperCase()),
                        Map.Entry::getValue
                ));
    }
}
