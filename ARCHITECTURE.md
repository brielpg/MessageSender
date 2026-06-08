# Arquitetura — MessageSender

## Visão Geral

MessageSender é um serviço consumer que processa mensagens recebidas via RabbitMQ e as encaminha para os canais apropriados (Email, WhatsApp, SMS) utilizando provedores configurados por cliente.

## Princípios Arquiteturais

- **100% event-driven**: nenhum endpoint REST; toda comunicação é assíncrona via fila
- **Provider plugável**: cada cliente configura seus próprios provedores; novos provedores são adicionados via nova implementação de interface, sem modificar código existente
- **Stateless**: o serviço não mantém estado em memória; toda configuração está no MongoDB
- **Fail-fast com DLQ**: mensagens com falha após retentativas vão para Dead Letter Queue para investigação manual

## Diagrama de Componentes

```
┌──────────────────┐
│  Sistema Externo │
│  (produtor)      │
└────────┬─────────┘
         │ RabbitMQ
         │
┌────────▼──────────────────────────────────┐
│  RabbitMQ                                 │
│                                           │
│  Exchange: message.exchange (direct)      │
│                                           │
│  ┌──────────────────┐  ┌────────────────┐ │
│  │ message.send     │  │ message.client │ │
│  │ .queue           │  │ .queue         │ │
│  └────────┬─────────┘  └──────┬─────────┘ │
│           │                   │           │
│  ┌────────▼─────────┐  ┌──────▼───────┐   │
│  │ message.send.dlq │  │              │   │
│  │ (DLQ)            │  │              │   │
│  └──────────────────┘  │              │   │
└────────┬───────────────┴──────────────┴───┘
         │
         │
┌────────▼────────────────────────────────┐
│  Consumer Layer                         │
│                                         │
│  SendMessageListener                    │
│  ClientRegistrationListener             │
└────────┬────────────────────────────────┘
         │
         │
┌────────▼────────────────────────────────┐
│  Service Layer                          │
│                                         │
│  MessageOrchestrator                    │
│    - busca Client no MongoDB            │
│    - descobre canais a processar        │
│    - delega para ProviderFactory        │
│                                         │
│  ClientService                          │
│    - salva/atualiza Client no MongoDB   │
└────────┬────────────────────────────────┘
         │
         │
┌────────▼────────────────────────────────┐
│  Provider Layer (Strategy Pattern)      │
│                                         │
│  ProviderFactory                        │
│    - cria MessageSender conforme config │
│                                         │
│  ┌──────────────────┐                   │
│  │ MessageSender    │  ← interface      │
│  │ (interface)      │                   │
│  └──┬───────────┬───┘                   │
│     │           │                       │
│     ▼           ▼                       │
│  ┌──────┐  ┌─────────┐  ┌────┐          │
│  │Email │  │WhatsApp │  │Sms │          │
│  └──────┘  └─────────┘  └────┘          │
└─────────────────────────────────────────┘
```

## Fluxo de Mensagens

### 1. Cadastro de Cliente

```
Sistema Externo
  → publica no exchange message.exchange
  → routing key: message.client.register
  → payload: RegisterClientDTO
  → fila: message.client.queue
  → ClientRegistrationListener
   → ClientService.register()
  → MongoDB (collection: clients)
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

| Item        | Nome                      | Tipo         |
|-------------|---------------------------|--------------|
| Exchange    | `message.exchange`        | direct       |
| Queue       | `message.send.queue`      | —            |
| Queue       | `message.client.queue`    | —            |
| Queue       | `message.send.dlq`        | DLQ          |
| Routing Key | `message.send`            | send.queue   |
| Routing Key | `message.client.register` | client.queue |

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
        "port": 587,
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

---

### SendMessageDTO (recebido na fila `message.send.queue`)

```json
{
  "messageId": "uuid-v4",
  "clientId": "oficina-123",
  "channels": ["EMAIL", "WHATSAPP"],
  "to": "cliente@email.com",
  "subject": "Assunto da mensagem",
  "body": "Conteúdo da mensagem"
}
```

---

### RegisterClientDTO (recebido na fila `message.client.register`)

```json
{
  "clientId": "oficina-123",
  "name": "Oficina do João",
  "providers": {
    "EMAIL": {
      "type": "SMTP",
      "config": {
        "host": "smtp.oficina.com",
        "port": 587,
        "username": "contato@oficina.com",
        "password": "senha-aqui"
      }
    },
    "WHATSAPP": {
      "type": "EVOLUTION_API",
      "config": {
        "baseUrl": "https://evo.oficina.com",
        "apiKey": "abc123",
        "instanceName": "oficina-principal"
      }
    },
    "SMS": {
      "type": "TWILIO",
      "config": {
        "accountSid": "AC...",
        "authToken": "abc...",
        "fromNumber": "+5511999999999"
      }
    }
  }
}
```

---

## Estrutura de Pacotes

```
br.com.message_sender
├── config/
│   ├── RabbitConfig.java             # Beans do RabbitMQ (queues, exchanges, DLQ)
│   └── MongoConfig.java              # Configuração MongoDB com @EnableMongoAuditing
│
├── domain/
│   ├── model/
│   │   ├── Client.java               # Entidade de domínio do cliente
│   │   ├── ProviderConfig.java       # Configuração de um provedor
│   │   └── ProviderConfigMap.java    # Mapa de provedores por canal
│   ├── enums/
│   │   ├── ChannelType.java          # EMAIL, WHATSAPP, SMS
│   │   └── ProviderType.java         # SMTP, EVOLUTION_API, TWILIO
│   ├── repository/
│   │   └── ClientRepository.java     # MongoDB Repository (Spring Data)
│   ├── service/
│   │   ├── MessageOrchestrator.java  # Orquestra o fluxo de envio multicanal
│   │   └── ClientService.java        # Gerencia cadastro de clientes
│   └── exception/
│       ├── ProviderNotFoundException.java  # Provider não configurado para o canal
│       └── MessageSendException.java       # Erro no envio da mensagem
│
├── consumer/
│   ├── dto/
│   │   ├── SendMessageDTO.java       # Payload de entrada para envio
│   │   └── RegisterClientDTO.java    # Payload de entrada para cadastro
│   └── listener/
│       ├── SendMessageListener.java         # Consumer da fila de envio
│       └── ClientRegistrationListener.java  # Consumer da fila de cadastro
│
├── provider/
│   ├── MessageSender.java           # Interface comum de envio
│   ├── email/
│   │   └── SmtpEmailSender.java     # Envio via JavaMail (SMTP)
│   ├── whatsapp/
│   │   └── EvolutionApiSender.java  # Envio via EvolutionAPI
│   ├── sms/
│   │   └── TwilioSmsSender.java     # Envio via Twilio SMS
│   └── ProviderFactory.java         # Factory que cria providers conforme config
```

---

## Design Patterns Aplicados

| Padrão         | Local                                      | Justificativa                                                    |
|----------------|--------------------------------------------|------------------------------------------------------------------|
| **Strategy**   | `MessageSender` interface + implementações | Novo provider = nova classe, sem modificar existentes (OCP)      |
| **Factory**    | `ProviderFactory`                          | Centraliza a criação dos providers com base na config do cliente |
| **Singleton**  | Beans Spring (padrão)                      | Uma instância por bean                                           |
| **DTO**        | `SendMessageDTO`, `RegisterClientDTO`      | Isolamento da camada de transporte                               |
| **Repository** | `ClientRepository`                         | Abstração do MongoDB                                             |

---

## Tratamento de Erros

1. Provider lança `MessageSendException` → `MessageOrchestrator.sendWithRetry()` captura
2. Se for a 1ª falha → loga warning e retenta imediatamente
3. Se for a 2ª falha → `MessageOrchestrator` propaga `MessageSendException`
4. `SendMessageListener` captura qualquer exceção e lança `AmqpRejectAndDontRequeueException`
5. RabbitMQ rejeita a mensagem (basic.nack com requeue=false) e roteia para a DLQ
6. Exceções de configuração (cliente não encontrado, provider ausente) → mesma DLQ direta, sem retry

---

## Observabilidade

- **Logs**: Logback padrão do Spring Boot, rotação de 5 arquivos, nível INFO
- **Sem métricas**: não há tracking nem dashboards (escopo inicial)
- **DLQ**: única fonte de mensagens com falha para análise
