# Arquitetura — MessageSender

## Visão Geral

MessageSender gerencia clientes via **API REST** e processa envio de mensagens de forma **assíncrona via RabbitMQ** utilizando provedores configurados por cliente.

## Princípios Arquiteturais

- **Híbrido síncrono/assíncrono**: cadastro de clientes via REST síncrono; envio de mensagens via fila assíncrona
- **Provider plugável**: cada cliente configura seus próprios provedores; novos provedores são adicionados via nova implementação de interface, sem modificar código existente
- **Stateless**: o serviço não mantém estado em memória; toda configuração está no MongoDB
- **Fail-fast com DLQ**: mensagens com falha após retentativas vão para Dead Letter Queue para investigação manual

## Diagrama de Componentes

```
┌───────────────┐
│  Sistemas     │
│  Externos     │
└───┬───┬───────┘
    │   │
    │   │ HTTP POST /api/clients  (cadastro)
    │   └─────────────────────┐
    │                         │
    │                  ┌──────▼───────────────┐
    │                  │  ApiKeyFilter        │
    │                  │  (X-API-Key)         │
    │                  └──────┬───────────────┘
    │                         │
    │                  ┌──────▼───────────────┐
    │                  │  ClientController    │
    │                  │  (REST CRUD)         │
    │                  └──────────────────────┘
    │                         
    │     RabbitMQ            
    │     (envio)       ┌─────────────┐
    └──────────────────►│  RabbitMQ   │
                        │             │
                        │ Exchange:   │
                        │ message.    │
                        │ exchange    │
                        │ (direct)    │
                        └──────┬──────┘
                               │
                   ┌───────────▼───────────┐
                   │ message.send.queue    │
                   └───────────┬───────────┘
                               │
                   ┌───────────▼───────────┐
                   │ SendMessageListener   │
                   └───────────┬───────────┘
                               │
                   ┌───────────▼───────────┐
                   │ MessageOrchestrator   │
                   └───────────┬───────────┘
                               │
                   ┌───────────▼───────────┐
                   │ ProviderFactory       │
                   │ → MessageSender       │
                   │   (Strategy)          │
                   └───────────────────────┘
```

## Fluxo de Mensagens

### 1. Cadastro de Cliente

```
Cliente HTTP → POST /api/clients (X-API-Key)
  → ApiKeyFilter valida chave
  → ClientController.create()
  → ClientService.register()
  → MongoDB (collection: clients)
  ← 201 Created (ClientResponse JSON)
```

### 2. Envio de Mensagem

```
Sistema Externo
  → publica no exchange message.exchange
  → routing key: message.send
  → payload: SendMessageDTO
  → fila: message.send.queue
  → SendMessageListener
  → MessageOrchestrator.process()
      → busca Client no MongoDB (clientId)
      → valida canais solicitados vs provedores configurados
      → para cada canal em channels:
          → ProviderFactory.create(channel, client)
          → sender.send(message)
          → se sucesso: loga e continua
          → se falha:
              → 1ª tentativa: loga erro, tenta novamente
              → 2ª falha: move para DLQ
```

### 3. Fluxo de Erro (DLQ)

```
Provider lança exceção → retry → 2ª falha
  → MessageOrchestrator propaga MessageSendException
  → SendMessageListener lança AmqpRejectAndDontRequeueException
  → RabbitMQ move mensagem para message.send.dlq
  → Mensagem fica na DLQ até reprocessamento manual
  → Operador investiga, corrige causa (ex: provider desconfigurado)
  → Operador republica manualmente na fila original
```

## Topologia RabbitMQ

| Item        | Nome                 | Tipo       |
|-------------|----------------------|------------|
| Exchange    | `message.exchange`   | direct     |
| Queue       | `message.send.queue` | —          |
| Queue       | `message.send.dlq`   | DLQ        |
| Routing Key | `message.send`       | send.queue |

### Configuração da DLQ

A fila `message.send.queue` deve ser configurada com:
- `x-dead-letter-exchange`: (default, república no mesmo exchange)
- `x-dead-letter-routing-key`: `message.send.dlq`

## MongoDB

### Coleção: `clients`

```json
{
  "_id": "client-id-unico",
  "name": "Nome do Cliente",
  "createdAt": "2026-06-08T10:00:00Z",
  "updatedAt": "2026-06-08T10:00:00Z",
  "providers": {
    "EMAIL": {
      "enabled": true,
      "type": "SMTP",
      "config": {
        "host": "smtp.cliente.com",
        "username": "email@cliente.com",
        "password": "senha-criptografada"
      }
    },
    "WHATSAPP": {
      "enabled": true,
      "type": "EVOLUTION_API",
      "config": {
        "baseUrl": "https://evo.cliente.com",
        "apiKey": "chave-api",
        "instanceName": "instancia-principal"
      }
    },
    "SMS": {
      "enabled": false,
      "type": "TWILIO",
      "config": {
        "accountSid": "...",
        "authToken": "...",
        "fromNumber": "+5511999999999"
      }
    }
  }
}
```

Obs: Senhas e tokens devem ser criptografados em repouso no MongoDB.

## Formato das Mensagens (DTOs)

### SendMessageDTO (recebido na fila `message.send.queue`)

```json
{
  "clientId": "oficina-123",
  "channels": ["EMAIL", "WHATSAPP"],
  "to": "cliente@email.com",
  "subject": "Assunto da mensagem",
  "body": "Conteúdo da mensagem"
}
```

## Estrutura de Pacotes

```
br.com.message_sender
├── application/
│   ├── dtos/
│   │   ├── SendMessageDTO.java          # Payload de entrada para envio (via fila)
│   │   ├── ClientRequest.java           # DTO de request para criar/atualizar cliente
│   │   └── ClientResponse.java          # DTO de response do cliente
│   └── services/
│       ├── MessageOrchestrator.java     # Orquestra o fluxo de envio multicanal
│       └── ClientService.java           # Gerencia cadastro de clientes
│
├── domain/
│   ├── enums/
│   │   ├── ChannelType.java             # EMAIL, WHATSAPP, SMS
│   │   └── ProviderType.java            # SMTP, EVOLUTION_API, TWILIO
│   ├── exception/
│   │   ├── ProviderNotFoundException.java   # Provider não configurado para o canal
│   │   └── MessageSendException.java        # Erro no envio da mensagem
│   └── model/
│       ├── Client.java                  # Entidade de domínio do cliente
│       └── ProviderConfig.java          # Configuração de um provedor (record)
│
└── infrastructure/
    ├── config/
    │   ├── RabbitConfig.java            # Beans do RabbitMQ (queues, exchanges, DLQ)
    │   ├── MongoConfig.java             # Configuração MongoDB (@EnableMongoAuditing)
    │   ├── ApiKeyFilter.java            # Filtro de autenticação via X-API-Key
    │   └── FilterConfig.java            # Registro do filtro para /api/*
    ├── consumer/
    │   └── listener/
    │       └── SendMessageListener.java # Consumer da fila de envio
    ├── controllers/
    │   └── ClientController.java        # REST CRUD de clientes
    ├── repositories/
    │   └── ClientRepository.java        # MongoDB Repository (Spring Data)
    └── providers/
        ├── MessageSender.java           # Interface comum de envio (Strategy)
        ├── MessageSenderDTO.java        # DTO interno de envio para provedores
        ├── ProviderFactory.java         # Factory que cria providers conforme config
        ├── email/
        │   └── SmtpEmailSender.java     # Envio via JavaMail (SMTP)
        ├── whatsapp/
        │   └── EvolutionApiSender.java  # Envio via EvolutionAPI
        └── sms/
            └── TwilioSmsSender.java     # Envio via Twilio SMS
```

## Design Patterns Aplicados

| Padrão         | Local                                                                   | Justificativa                                                    |
|----------------|-------------------------------------------------------------------------|------------------------------------------------------------------|
| **Strategy**   | `MessageSender` interface + implementações                              | Novo provider = nova classe, sem modificar existentes (OCP)      |
| **Factory**    | `ProviderFactory`                                                       | Centraliza a criação dos providers com base na config do cliente |
| **Singleton**  | Beans Spring (padrão)                                                   | Uma instância por bean                                           |
| **DTO**        | `ClientRequest`, `ClientResponse`, `SendMessageDTO`, `MessageSenderDTO` | Isolamento das camadas de transporte                             |
| **Repository** | `ClientRepository`                                                      | Abstração do MongoDB                                             |
| **Filter**     | `ApiKeyFilter`                                                          | Segurança via header X-API-Key antes do controller               |

---

## Tratamento de Erros

1. Provider lança `MessageSendException` → `MessageOrchestrator.sendWithRetry()` captura
2. Se for a 1ª falha → loga warning e retenta imediatamente
3. Se for a 2ª falha → `MessageOrchestrator` propaga `MessageSendException`
4. `SendMessageListener` captura qualquer exceção e lança `AmqpRejectAndDontRequeueException`
5. RabbitMQ rejeita a mensagem (basic.nack com requeue=false) e roteia para a DLQ
6. Exceções de configuração (cliente não encontrado, provider ausente) → mesma DLQ direta, sem retry

## Observabilidade

- **Logs**: Logback padrão do Spring Boot, com messageId em todas as operações
- **API Docs**: Swagger UI via springdoc-openapi (`/swagger-ui.html`)
- **DLQ**: única fonte de mensagens com falha para análise
