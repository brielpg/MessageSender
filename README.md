# MessageSender

Plataforma para envio de mensagens multicanal (Email, WhatsApp, SMS) com consumo via RabbitMQ e provedores plugáveis por cliente.

---

## Visão Geral

O MessageSender é um serviço **100% consumer**, não possui endpoints REST. Sistemas externos publicam mensagens no RabbitMQ e o serviço as consome, roteia para os canais adequados e realiza o envio através dos provedores configurados por cliente.

Cada cliente cadastra seus próprios provedores de envio. Uma única mensagem pode ser disparada em múltiplos canais simultaneamente.

---

## Stack Tecnológica

- Java 17
- Spring Boot 4x
- Maven
- RabbitMQ
- MongoDB

---

## Providers Suportados

| Canal    | Provider     | Configuração                      |
|----------|--------------|-----------------------------------|
| Email    | SMTP         | host, port, username, password    |
| WhatsApp | EvolutionAPI | baseUrl, apiKey, instanceName     |
| SMS      | Twilio       | accountSid, authToken, fromNumber |

---

## Como Funciona

1. Sistema externo publica um `RegisterClientDTO` na fila `message.client.queue` para cadastrar/atualizar um cliente com seus provedores
2. Sistema externo publica um `SendMessageDTO` na fila `message.send.queue` para solicitar o envio de uma mensagem
3. O MessageSender processa a mensagem, identifica o cliente no MongoDB e instancia os provedores corretos
4. Para cada canal solicitado, tenta o envio
5. Se falhar, faz **1 retentativa**, se falhar novamente, move para a **DLQ** para análise manual

---

## Estrutura do Projeto

```
br.com.message_sender
├── config/           # Configurações Spring, RabbitMQ, MongoDB
├── domain/           # Modelos de domínio e repositórios
│   ├── model/
│   ├── enums/
│   ├── service/
│   ├── exception/
│   └── repository/
├── consumer/         # Listeners RabbitMQ e DTOs de entrada
│   ├── dto/
│   └── listener/
├── provider/         # Interface e implementações de provedores
│   ├── email/
│   ├── whatsapp/
│   ├── sms/
│   └── ProviderFactory.java
```
