# MessageSender

Plataforma para envio de mensagens multicanal (Email, WhatsApp, SMS) com consumo via RabbitMQ e provedores plugáveis por cliente.

---

## Visão Geral

O MessageSender gerencia o cadastro de clientes via **API REST** e processa o envio de mensagens de forma **assíncrona via RabbitMQ** (100% consumer para envio).

Cada cliente cadastra seus próprios provedores de envio através da API. Uma única mensagem pode ser disparada em múltiplos canais simultaneamente.

---

## Stack Tecnológica

- Java 17
- Spring Boot 4x
- Maven
- RabbitMQ
- MongoDB

---

## API REST — Clientes

### Autenticação

Todas as requisições para `/api/*` exigem o header `X-API-Key`.  
A chave é configurada via `app.api-key`.

| Método | Rota                | Descrição                |
|--------|---------------------|--------------------------|
| POST   | `/api/clients`      | Criar novo cliente       |
| PUT    | `/api/clients/{id}` | Atualizar cliente        |
| GET    | `/api/clients/{id}` | Buscar cliente por ID    |
| GET    | `/api/clients`      | Listar todos os clientes |
| DELETE | `/api/clients/{id}` | Remover cliente          |

### Exemplo — Criar cliente

```json
POST /api/clients
X-API-Key: dev-key-123
Content-Type: application/json

{
  "clientId": "oficina-123",
  "name": "Oficina do João",
  "providers": {
    "email": {
      "enabled": true,
      "type": "SMTP",
      "config": {
        "host": "smtp.oficina.com",
        "port": 587,
        "username": "contato@oficina.com",
        "password": "senha-aqui"
      }
    },
    "whatsapp": {
      "enabled": true,
      "type": "EVOLUTION_API",
      "config": {
        "baseUrl": "https://evo.oficina.com",
        "apiKey": "abc123",
        "instanceName": "oficina-principal"
      }
    }
  }
}
```

### Exemplo — Enviar mensagem

```
→ Publicar no exchange message.exchange com routing key message.send
→ Fila: message.send.queue
→ Payload:
```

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

## Providers Suportados

| Canal    | Provider     | Configuração                      |
|----------|--------------|-----------------------------------|
| Email    | SMTP         | host, port, username, password    |
| WhatsApp | EvolutionAPI | baseUrl, apiKey, instanceName     |
| SMS      | Twilio       | accountSid, authToken, fromNumber |

---

## Como Funciona

1. Sistema externo cadastra/atualiza clientes via **REST API** (`POST/PUT /api/clients`)
2. Sistema externo publica um `SendMessageDTO` no exchange `message.exchange` com routing key `message.send`
3. O `SendMessageListener` consome a mensagem da fila `message.send.queue`
4. `MessageOrchestrator` identifica o cliente no MongoDB e instancia os provedores corretos
5. Para cada canal solicitado, tenta o envio
6. Se falhar, faz **1 retentativa**; se falhar novamente, move para a **DLQ** para análise manual

---

## Estrutura do Projeto

```
br.com.message_sender
├── config/           # Configurações Spring, RabbitMQ, MongoDB, segurança
├── controller/       # REST Controller e DTOs de request/response
│   └── dto/
├── domain/           # Modelos de domínio e repositórios
│   ├── model/
│   ├── enums/
│   ├── service/
│   ├── exception/
│   └── repository/
├── consumer/         # Listener RabbitMQ e DTO de entrada (envio)
│   ├── dto/
│   └── listener/
├── provider/         # Interface e implementações de provedores
│   ├── email/
│   ├── whatsapp/
│   ├── sms/
│   └── ProviderFactory.java
```
