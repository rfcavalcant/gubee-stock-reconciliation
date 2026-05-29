# DECISIONS

## Interpretação do problema

Modelei o problema como reconciliação orientada a eventos, em que o saldo atual é apenas uma projeção materializada do histórico de movimentos. O objetivo principal da aplicação é garantir consistência e auditabilidade mesmo com duplicidade, concorrência e eventos fora de ordem.

## Fonte da verdade adotada

`StockMovement` é a fonte da verdade. Cada mudança de saldo gera um movimento imutável com `quantityChange` e `balanceAfter`, e `StockBalance` existe apenas como projeção para leitura rápida.

## Idempotência

Usei `ProcessedEvent` com `eventId` único. O processamento verifica se o `eventId` já foi registrado; em caso afirmativo, devolve `IGNORED`. A unique constraint no banco funciona como segunda proteção contra corridas entre instâncias concorrentes.

## Duplicidade lógica

A duplicidade lógica foi tratada pela chave de negócio `type + accountId + externalOrderId + sku`, consultando o histórico já aplicado. Para recomposições de estoque, há uma segunda proteção: `ORDER_CANCELLED` e `MARKETPLACE_STOCK_RESTORED` são tratados como eventos restaurativos mutuamente exclusivos para o mesmo pedido.

## Eventos fora de ordem

Quando chega um `ORDER_CANCELLED` sem `ORDER_CREATED` correspondente, o payload é persistido em `PendingEvent` com status `PENDING`. Quando o `ORDER_CREATED` chega depois, a aplicação processa o movimento de criação, reaplica o cancelamento pendente na ordem correta e marca o registro como `RESOLVED`.

## Concorrência

A projeção `StockBalance` usa `@Version` para optimistic locking. Em conflito, o caso de uso é reexecutado em um loop com limite de tentativas usando `TransactionTemplate`, mantendo o domínio isolado do framework. Se a baixa levaria o saldo a negativo, o evento é rejeitado como inconsistente.

## Múltiplas instâncias

A aplicação é stateless. Em múltiplas instâncias, a consistência fica centralizada no PostgreSQL por meio de transações ACID, unique constraint para idempotência e optimistic locking para disputa de saldo.

## Chave de controle de estoque (SKU global da conta vs marketplace)

Optei por controlar o saldo por `accountId + sku`, tratando o estoque como global da conta. O `marketplace` é registrado como atributo do movimento, para auditoria e rastreabilidade, mas não compõe a chave do saldo. A razão é que o estoque físico é único por conta/SKU: o mesmo item anunciado em marketplaces diferentes consome do mesmo saldo real. Controlar por marketplace fragmentaria um estoque que, no mundo físico, é compartilhado, abrindo risco de vender além do disponível. Eventos como `MARKETPLACE_STOCK_RESTORED` carregam o marketplace para fins de auditoria, mas a recomposição incide sobre o saldo único da conta.

## Justificativa de não usar Kafka

Optei por processamento interno via REST em vez de Kafka. O desafio foca em consistência, idempotência e rastreabilidade, problemas de domínio, não de throughput ou desacoplamento. Kafka adicionaria complexidade operacional sem agregar ao que está sendo avaliado, e a instrução de priorizar simplicidade reforçou a escolha. A arquitetura hexagonal isola o domínio, então plugar um consumer Kafka no futuro exigiria apenas um novo adapter de entrada, sem tocar na lógica de negócio.

## Trade-offs assumidos

- Reaproveitei `PendingEvent` como registro de problemas operacionais para manter a simplicidade do modelo persistente.
- Preferi um payload único com campos opcionais e validação por tipo no DTO, em vez de uma hierarquia polimórfica mais extensa, para reduzir custo de manutenção.
- O retry de concorrência foi implementado manualmente para evitar acoplamento do domínio ao Spring Retry.

## Partes simplificadas por causa do prazo

- Não modelei uma tabela separada para inconsistências definitivas.
- A estratégia de resolução fora de ordem ficou especializada no fluxo obrigatório de cancelamento antes da criação.

## O que faria diferente em produção

- Adicionaria observabilidade completa com métricas de conflito, eventos pendentes e inconsistências por conta/SKU.
- Criaria uma entidade dedicada para inconsistências e uma fila de reprocessamento operacional.
- Consideraria Kafka para alto volume e desacoplamento entre produtores e reconciliador.
- Particionaria processamento e persistência por `accountId + sku` para escalar escrita concorrente.
- Endureceria a idempotência distribuída e o controle de retries com políticas e dead-letter claras.
- Adicionaria autenticação, autorização e rate limiting nos endpoints.
