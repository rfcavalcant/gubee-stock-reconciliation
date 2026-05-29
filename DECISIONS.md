# DECISIONS

## Interpretacao do problema

Modelei o problema como reconciliacao orientada a eventos, em que o saldo atual e apenas uma projecao materializada do historico de movimentos. O objetivo principal da aplicacao e garantir consistencia e auditabilidade mesmo com duplicidade, concorrencia e eventos fora de ordem.

## Fonte da verdade adotada

`StockMovement` e a fonte da verdade. Cada mudanca de saldo gera um movimento imutavel com `quantityChange` e `balanceAfter`, e `StockBalance` existe apenas como projecao para leitura rapida.

## Idempotencia

Usei `ProcessedEvent` com `eventId` unico. O processamento verifica se o `eventId` ja foi registrado; em caso afirmativo, devolve `IGNORED`. A unique constraint no banco funciona como segunda protecao contra corridas entre instancias concorrentes.

## Duplicidade logica

A duplicidade logica foi tratada pela chave de negocio `type + accountId + externalOrderId + sku`, consultando o historico ja aplicado. Para recomposicoes de estoque, ha uma segunda protecao: `ORDER_CANCELLED` e `MARKETPLACE_STOCK_RESTORED` sao tratados como eventos restaurativos mutuamente exclusivos para o mesmo pedido.

## Eventos fora de ordem

Quando chega um `ORDER_CANCELLED` sem `ORDER_CREATED` correspondente, o payload e persistido em `PendingEvent` com status `PENDING`. Quando o `ORDER_CREATED` chega depois, a aplicacao processa o movimento de criacao, reaplica o cancelamento pendente na ordem correta e marca o registro como `RESOLVED`.

## Concorrencia

A projecao `StockBalance` usa `@Version` para optimistic locking. Em conflito, o caso de uso e reexecutado em um loop com limite de tentativas usando `TransactionTemplate`, mantendo o dominio isolado do framework. Se a baixa levaria o saldo a negativo, o evento e rejeitado como inconsistente.

## Multiplas instancias

A aplicacao e stateless. Em multiplas instancias, a consistencia fica centralizada no PostgreSQL por meio de transacoes ACID, unique constraint para idempotencia e optimistic locking para disputa de saldo.

## Justificativa de NAO usar Kafka

Optei por processamento interno via REST em vez de Kafka. O desafio foca em consistencia, idempotencia e rastreabilidade, problemas de dominio, nao de throughput ou desacoplamento. Kafka adicionaria complexidade operacional sem agregar ao que esta sendo avaliado, e a instrucao de priorizar simplicidade reforcou a escolha. A arquitetura hexagonal isola o dominio, entao plugar um consumer Kafka no futuro exigiria apenas um novo adapter de entrada, sem tocar na logica de negocio.

## Trade-offs assumidos

- Reaproveitei `PendingEvent` como registro de problemas operacionais para manter a simplicidade do modelo persistente.
- Preferi um payload unico com campos opcionais e validacao por tipo no DTO, em vez de uma hierarquia polimorfica mais extensa, para reduzir custo de manutencao.
- O retry de concorrencia foi implementado manualmente para evitar acoplamento do dominio ao Spring Retry.

## Partes simplificadas por causa do prazo

- Nao modelei uma tabela separada para inconsistencias definitivas.
- A estrategia de resolucao fora de ordem ficou especializada no fluxo obrigatorio de cancelamento antes da criacao.

## O que faria diferente em producao

- Adicionaria observabilidade completa com metricas de conflito, eventos pendentes e inconsistencias por conta/SKU.
- Criaria uma entidade dedicada para inconsistencias e uma fila de reprocessamento operacional.
- Consideraria Kafka para alto volume e desacoplamento entre produtores e reconciliador.
- Particionaria processamento e persistencia por `accountId + sku` para escalar escrita concorrente.
- Endureceria a idempotencia distribuida e o controle de retries com politicas e dead-letter claras.
- Adicionaria autenticacao, autorizacao e rate limiting nos endpoints.
