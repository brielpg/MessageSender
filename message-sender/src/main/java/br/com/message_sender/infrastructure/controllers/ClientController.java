package br.com.message_sender.infrastructure.controllers;

import br.com.message_sender.application.dtos.ClientRequest;
import br.com.message_sender.application.dtos.ClientResponse;
import br.com.message_sender.domain.model.Client;
import br.com.message_sender.application.services.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @PostMapping
    public ResponseEntity<ClientResponse> create(@RequestBody @Valid ClientRequest request) {
        Client client = clientService.register(request.clientId(), request.name(), request.providers());
        return ResponseEntity.status(HttpStatus.CREATED).body(ClientResponse.from(client));
    }

    @GetMapping
    public ResponseEntity<List<ClientResponse>> listAll() {
        List<ClientResponse> clients = clientService.listAll().stream()
                .map(ClientResponse::from)
                .toList();
        return ResponseEntity.ok(clients);
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<ClientResponse> findById(@PathVariable String clientId) {
        return clientService.findById(clientId)
                .map(client -> ResponseEntity.ok(ClientResponse.from(client)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{clientId}")
    public ResponseEntity<ClientResponse> update(@PathVariable String clientId, @RequestBody @Valid ClientRequest request) {
        Client client = clientService.update(clientId, request.name(), request.providers());
        return ResponseEntity.ok(ClientResponse.from(client));
    }

    @DeleteMapping("/{clientId}")
    public ResponseEntity<Void> delete(@PathVariable String clientId) {
        clientService.delete(clientId);
        return ResponseEntity.noContent().build();
    }
}
