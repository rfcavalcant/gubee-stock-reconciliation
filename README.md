# gubee-stock-reconciliation

Serviço backend em Java 21 + Spring Boot 3 para reconciliação de estoque por `accountId + sku`, com histórico auditável de movimentos, idempotência por `eventId`, detecção de duplicidade lógica e tratamento de eventos fora de ordem.

## Tecnologias

- Java 21
- Spring Boot 3.5
- Spring Web
- Spring Data JPA
- PostgreSQL
- Flyway
- springdoc-openapi / Swagger
- JUnit 5 + Mockito
- Testcontainers
- Docker Compose

## Como rodar

1. Suba o PostgreSQL:

```bash
docker compose up -d postgres
```

2. Exporte as variáveis de ambiente se quiser sobrescrever os defaults:

```bash
DB_URL=jdbc:postgresql://localhost:5432/gubee_stock
DB_USERNAME=gubee
DB_PASSWORD=gubee
```

3. Inicie a aplicação:

```bash
mvn spring-boot:run
```

4. Acesse a documentação:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## Endpoints

- `POST /events`
- `GET /stocks/{accountId}/{sku}`
- `GET /stocks/{accountId}/{sku}/history`
- `GET /inconsistencies`

## Exemplos de requisição

### STOCK_ADJUSTED

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-adjust-1",
    "type": "STOCK_ADJUSTED",
    "accountId": "acc-1",
    "sku": "SKU-123",
    "available": 10,
    "occurredAt": "2026-05-29T10:00:00Z"
  }'
```

### ORDER_CREATED

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-order-created-1",
    "type": "ORDER_CREATED",
    "accountId": "acc-1",
    "sku": "SKU-123",
    "quantity": 2,
    "externalOrderId": "order-100",
    "occurredAt": "2026-05-29T10:01:00Z"
  }'
```

### ORDER_CANCELLED

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-order-cancelled-1",
    "type": "ORDER_CANCELLED",
    "accountId": "acc-1",
    "sku": "SKU-123",
    "quantity": 2,
    "externalOrderId": "order-100",
    "occurredAt": "2026-05-29T10:02:00Z"
  }'
```

### STOCK_SYNC_SENT

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-sync-1",
    "type": "STOCK_SYNC_SENT",
    "accountId": "acc-1",
    "sku": "SKU-123",
    "quantitySent": 8,
    "marketplace": "mercado-livre",
    "occurredAt": "2026-05-29T10:03:00Z"
  }'
```

### MARKETPLACE_STOCK_RESTORED

```bash
curl -X POST http://localhost:8080/events \
  -H "Content-Type: application/json" \
  -d '{
    "eventId": "evt-restored-1",
    "type": "MARKETPLACE_STOCK_RESTORED",
    "accountId": "acc-1",
    "sku": "SKU-123",
    "quantity": 2,
    "externalOrderId": "order-100",
    "marketplace": "mercado-livre",
    "occurredAt": "2026-05-29T10:04:00Z"
  }'
```

### Consultar saldo atual

```bash
curl http://localhost:8080/stocks/acc-1/SKU-123
```

### Consultar histórico

```bash
curl http://localhost:8080/stocks/acc-1/SKU-123/history
```

### Consultar inconsistências

```bash
curl http://localhost:8080/inconsistencies
```

## Como rodar os testes

### Todos os testes

```bash
mvn test
```

### Observação sobre Testcontainers

Os testes de integração usam PostgreSQL real via Testcontainers. Se o Docker não estiver disponível no ambiente, eles serão automaticamente marcados como `skipped`; os testes unitários continuam executando normalmente.

## Limitações conhecidas

- `PendingEvent` foi reutilizado para armazenar pendências e inconsistências operacionais, para manter a modelagem pedida sem introduzir outra tabela de auditoria de problemas.
- A resolução automática de pendência cobre o caso obrigatório `ORDER_CANCELLED` antes de `ORDER_CREATED`; outros fluxos fora de ordem poderiam ganhar uma estratégia mais genérica.
- A suíte de integração depende de Docker ativo para validar de fato os cenários com Postgres real.
- Não há autenticação, métricas customizadas nem tracing distribuído porque o foco ficou em consistência do domínio.
