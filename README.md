# gubee-stock-reconciliation

Backend Spring Boot e front-end Angular para demonstracao visual de reconciliacao de estoque orientada a eventos.

## Estrutura

- Backend Spring Boot: raiz do repositorio
- Front-end Angular: [frontend](/C:/Users/rafa_/IdeaProjects/pantheon/gubee-stock-reconciliation/frontend)
- Classe CORS para a API: [WebCorsConfig.java](/C:/Users/rafa_/IdeaProjects/pantheon/gubee-stock-reconciliation/src/main/java/com/gubee/stockreconciliation/config/WebCorsConfig.java)

## Pre-requisitos

- Java 21
- Node.js 22+
- npm 10+
- Docker ativo para o PostgreSQL local

## Como rodar o backend

1. Suba o PostgreSQL:

```bash
docker compose up -d postgres
```

2. Se quiser sobrescrever os defaults:

```bash
DB_URL=jdbc:postgresql://localhost:5432/gubee_stock
DB_USERNAME=gubee
DB_PASSWORD=gubee
```

3. Inicie a aplicacao:

```bash
mvn spring-boot:run
```

4. Confira a API:

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

## CORS para o Angular

O arquivo [WebCorsConfig.java](/C:/Users/rafa_/IdeaProjects/pantheon/gubee-stock-reconciliation/src/main/java/com/gubee/stockreconciliation/config/WebCorsConfig.java) ja foi adicionado no pacote `com.gubee.stockreconciliation.config`.

Se voce quiser copiar manualmente para outro projeto Spring, coloque a classe em:

`src/main/java/com/gubee/stockreconciliation/config/WebCorsConfig.java`

Ela libera `http://localhost:4200` para:

- `POST /events`
- `GET /stocks/**`
- `GET /inconsistencies`

## Como rodar o front-end

1. Entre na pasta do app Angular:

```bash
cd frontend
```

2. Instale as dependencias:

```bash
npm install
```

3. Rode em modo dev:

```bash
ng serve
```

4. Abra:

`http://localhost:4200`

## O que foi implementado no front-end

- Angular 21 com standalone components
- Navegacao por rotas em 4 secoes
- `StockService` centralizando as 4 chamadas HTTP
- Tipagem forte com interfaces para request e response
- Formulario dinamico de eventos com `eventId` sugerido por UUID e loading nos botoes
- Tratamento visual para `PROCESSED`, `IGNORED`, `PENDING` e `INCONSISTENT`
- Consulta de saldo com destaque numerico
- Tabela de historico com variacoes positivas e negativas
- Painel de inconsistencias com status destacados

## Roteiro sugerido para a demo

Use `accountId = acc-1` e `sku = SKU-123` em toda a demonstracao.

1. Aba "Enviar Evento": envie `STOCK_ADJUSTED` com `available = 10` e `occurredAt = 2026-06-09T14:00:00Z`.
   Resultado esperado: `PROCESSED`

2. Ainda em "Enviar Evento": troque para `ORDER_CREATED`, use `quantity = 2`, `externalOrderId = order-100` e `occurredAt = 2026-06-09T14:01:00Z`.
   Resultado esperado: `PROCESSED`

3. Aba "Consultar Saldo": consulte `acc-1 / SKU-123`.
   Resultado esperado: saldo `8`

4. Aba "Historico": consulte o mesmo SKU.
   Resultado esperado: ajuste inicial com variacao positiva e criacao do pedido com variacao negativa

5. Volte em "Enviar Evento" e reenvie exatamente o mesmo `eventId` do passo 2.
   Resultado esperado: `IGNORED`

6. Envie `ORDER_CANCELLED` para `externalOrderId = order-999`, `quantity = 1` e `occurredAt = 2026-06-09T14:02:00Z`.
   Resultado esperado: `PENDING`

7. Aba "Inconsistencias": clique em atualizar.
   Resultado esperado: o cancelamento fora de ordem aparece como `PENDING`

8. Envie um novo `ORDER_CREATED` com `externalOrderId = order-oversell`, `quantity = 20` e `occurredAt = 2026-06-09T14:03:00Z`.
   Resultado esperado: `INCONSISTENT`

9. Atualize "Inconsistencias" novamente.
   Resultado esperado: a lista mostra a pendencia do passo 6 e a inconsistencia por saldo insuficiente do passo 8

10. Opcional: envie `STOCK_SYNC_SENT` com `quantitySent = 8` e `marketplace = mercado-livre`.
    Resultado esperado: `PROCESSED`, sem alterar o saldo interno

## Troubleshooting rapido

- Erro de CORS:
  Confirme que a classe `WebCorsConfig` esta no backend e reinicie a API depois da mudanca.

- A API nao responde:
  Verifique se o backend esta ativo em `http://localhost:8080` e se o PostgreSQL do `docker compose` subiu corretamente.

- Porta 4200 ocupada:
  Rode `ng serve --port 4300` e atualize a origem liberada no `WebCorsConfig.java`.

- Porta 8080 ocupada:
  Suba o backend em outra porta e atualize `apiBaseUrl` em [stock.service.ts](/C:/Users/rafa_/IdeaProjects/pantheon/gubee-stock-reconciliation/frontend/src/app/core/stock.service.ts).

## Validacao

Backend:

```bash
mvn test
```

Front-end:

```bash
cd frontend
npm run build
```
