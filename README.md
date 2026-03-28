# Messaging Platform API

A multi-channel messaging platform built with **Kotlin + Spring Boot 3**, supporting Telegram (and extensible to WhatsApp, Instagram, Facebook). It provides a REST API to manage companies, channels, messaging instances, and messages, backed by MongoDB and RabbitMQ.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 1.9 / JVM 21 |
| Framework | Spring Boot 3.2 |
| Database | MongoDB 7 |
| Message Broker | RabbitMQ 3.13 |
| Auth | API Key (header-based) |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Container | Docker / Docker Compose |

---

## Architecture

The project follows **Hexagonal Architecture** (Ports & Adapters):

```
interfaces/          ← REST controllers, security filter, exception handler
application/         ← Use case interfaces (ports) + DTOs
  service/           ← Use case implementations
domain/              ← Domain models, enums, port interfaces
infrastructure/      ← MongoDB adapters, RabbitMQ publisher/consumer, Telegram client
```

### Message flow (outbound)

```
POST /v1/messages
  → MessageService.sendMessage()
  → persists Message (status: PENDING)
  → RabbitMessagePublisher → messaging.outbound.queue
  → OutboundMessageConsumer
  → TelegramClientAdapter.sendMessage()
  → updates Message status (SENT / FAILED)
```

---

## Getting Started

### Prerequisites

- Docker & Docker Compose

### 1. Configure environment

```bash
cp .env.example .env
```

Edit `.env` to set your values (defaults work for local development):

```env
APP_API_KEY=your-secret-api-key
SPRING_DATA_MONGODB_URI=mongodb://localhost:27017/messaging_platform
SPRING_RABBITMQ_HOST=localhost
SPRING_RABBITMQ_PORT=5672
SPRING_RABBITMQ_USERNAME=guest
SPRING_RABBITMQ_PASSWORD=guest
```

### 2. Run with Docker Compose

```bash
docker-compose up --build
```

This starts three containers:

| Container | Port |
|---|---|
| Spring Boot app | `8080` |
| MongoDB | `27017` |
| RabbitMQ | `5672` (AMQP), `15672` (management UI) |

The app waits for MongoDB and RabbitMQ to pass health checks before starting.

### 3. Run locally (without Docker)

Requires Java 21 and local MongoDB + RabbitMQ.

```bash
./gradlew bootRun
```

---

## API Documentation

Once running, Swagger UI is available at:

```
http://localhost:8080/api/swagger-ui/index.html
```

OpenAPI JSON spec:

```
http://localhost:8080/api/v3/api-docs
```

All `/v1/**` endpoints require the `X-API-Key` header. Obtain your key from the `apiKey` field when creating a company.

---

## API Overview

All endpoints are prefixed with `/api` (context path). All responses are wrapped in:

```json
{
  "success": true,
  "data": { ... },
  "error": null,
  "timestamp": "2025-01-01T00:00:00Z"
}
```

### Companies — `/v1/companies`

| Method | Path | Description |
|---|---|---|
| `POST` | `/v1/companies` | Create a company (returns API key) |
| `GET` | `/v1/companies` | List companies (paginated) |
| `GET` | `/v1/companies/{id}` | Get company by ID |
| `PUT` | `/v1/companies/{id}` | Update company |
| `DELETE` | `/v1/companies/{id}` | Deactivate company |
| `POST` | `/v1/companies/{id}/regenerate-key` | Regenerate API key |

### Channels — `/v1/companies/{companyId}/channels`

| Method | Path | Description |
|---|---|---|
| `POST` | `/v1/companies/{companyId}/channels` | Create a channel |
| `GET` | `/v1/companies/{companyId}/channels` | List channels (paginated) |
| `GET` | `/v1/companies/{companyId}/channels/{id}` | Get channel by ID |
| `PUT` | `/v1/companies/{companyId}/channels/{id}` | Update channel |
| `DELETE` | `/v1/companies/{companyId}/channels/{id}` | Delete channel |

### Instances — `/v1/channels/{channelId}/instances`

| Method | Path | Description |
|---|---|---|
| `POST` | `/v1/channels/{channelId}/instances?companyId=` | Create an instance |
| `GET` | `/v1/channels/{channelId}/instances` | List instances (paginated) |
| `GET` | `/v1/channels/{channelId}/instances/{id}` | Get instance by ID |
| `POST` | `/v1/channels/{channelId}/instances/{id}/connect` | Connect to provider |
| `POST` | `/v1/channels/{channelId}/instances/{id}/disconnect` | Disconnect from provider |
| `DELETE` | `/v1/channels/{channelId}/instances/{id}` | Delete instance |

### Messages — `/v1/messages`

| Method | Path | Description |
|---|---|---|
| `POST` | `/v1/messages` | Send a message (async, returns 202) |
| `GET` | `/v1/messages/{id}` | Get message by ID |
| `GET` | `/v1/messages?instanceId=` | List messages by instance (paginated) |
| `GET` | `/v1/messages/company/{companyId}` | List messages by company (paginated) |

---

## Quick Start Example

### 1. Create a company

```bash
curl -X POST http://localhost:8080/api/v1/companies \
  -H "Content-Type: application/json" \
  -H "X-API-Key: changeme-dev" \
  -d '{"name": "Acme Corp", "email": "admin@acme.com"}'
```

Save the `apiKey` from the response — use it as `X-API-Key` for all subsequent requests.

### 2. Create a channel

```bash
curl -X POST http://localhost:8080/api/v1/companies/{companyId}/channels \
  -H "Content-Type: application/json" \
  -H "X-API-Key: {apiKey}" \
  -d '{"name": "Support"}'
```

### 3. Create a Telegram instance (bot mode)

```bash
curl -X POST "http://localhost:8080/api/v1/channels/{channelId}/instances?companyId={companyId}" \
  -H "Content-Type: application/json" \
  -H "X-API-Key: {apiKey}" \
  -d '{
    "name": "Support Bot",
    "type": "TELEGRAM",
    "telegramConfig": {
      "apiId": 12345678,
      "apiHash": "your_api_hash",
      "botToken": "123456:ABC-DEF..."
    }
  }'
```

### 4. Send a message

```bash
curl -X POST http://localhost:8080/api/v1/messages \
  -H "Content-Type: application/json" \
  -H "X-API-Key: {apiKey}" \
  -d '{
    "instanceId": "{instanceId}",
    "recipientId": "123456789",
    "content": {
      "type": "TEXT",
      "text": "Hello from the platform!"
    }
  }'
```

---

## Key Concepts

### Instance Types

| Type | Status |
|---|---|
| `TELEGRAM` | Supported |
| `WHATSAPP` | Planned |
| `INSTAGRAM` | Planned |
| `FACEBOOK` | Planned |

### Message Statuses

```
PENDING → QUEUED → SENDING → SENT → DELIVERED → READ
                           ↘ FAILED
```

| Status | Meaning |
|---|---|
| `PENDING` | Created, not yet queued |
| `QUEUED` | Pushed to RabbitMQ |
| `SENDING` | Worker picked up, in flight |
| `SENT` | Acknowledged by provider |
| `DELIVERED` | Delivered to recipient |
| `READ` | Read by recipient (where supported) |
| `FAILED` | Permanent failure after retries (max 3) |
| `CANCELLED` | Cancelled before processing |

### Content Types

`TEXT` · `PHOTO` · `VIDEO` · `AUDIO` · `VOICE` · `DOCUMENT` · `STICKER` · `LOCATION` · `CONTACT`

### Telegram Instance Modes

- **Bot mode** — provide `botToken`
- **User account mode** — provide `phoneNumber` (requires OTP flow)
- `telegramConfig.apiId` and `apiHash` are always required (from [my.telegram.org](https://my.telegram.org))

---

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `APP_API_KEY` | `changeme-dev` | Master API key (used before any company exists) |
| `SPRING_DATA_MONGODB_URI` | `mongodb://localhost:27017/messaging_platform` | MongoDB connection URI |
| `SPRING_RABBITMQ_HOST` | `localhost` | RabbitMQ host |
| `SPRING_RABBITMQ_PORT` | `5672` | RabbitMQ AMQP port |
| `SPRING_RABBITMQ_USERNAME` | `guest` | RabbitMQ username |
| `SPRING_RABBITMQ_PASSWORD` | `guest` | RabbitMQ password |
| `SERVER_PORT` | `8080` | HTTP port |
| `TELEGRAM_SESSION_PATH` | `./sessions` | Path to store MTProto session files |

---

## RabbitMQ Queues

| Queue | Purpose |
|---|---|
| `messaging.outbound.queue` | Outbound messages to be sent |
| `messaging.outbound.dlq` | Dead-letter queue for failed outbound messages |
| `messaging.inbound.queue` | Inbound messages received from providers |
| `messaging.inbound.dlq` | Dead-letter queue for failed inbound processing |

RabbitMQ management UI: [http://localhost:15672](http://localhost:15672) (guest / guest)
