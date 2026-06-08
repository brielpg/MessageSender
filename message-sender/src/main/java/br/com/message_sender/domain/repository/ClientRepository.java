package br.com.message_sender.domain.repository;

import br.com.message_sender.domain.model.Client;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ClientRepository extends MongoRepository<Client, String> {
}
