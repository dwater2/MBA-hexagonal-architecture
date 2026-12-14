# MBA Hexagonal Architecture

Projeto Java 17 modular com arquitetura hexagonal e Clean Architecture.

## Subir o projeto

```powershell
.\gradlew.bat bootRun
```

Por padrao, a aplicacao utiliza as configuracoes de `infrastructure/src/main/resources/application.properties`.

## Executar a suite de testes

```powershell
.\gradlew.bat clean test
```

Os testes de integracao usam o perfil `test` e banco H2 em memoria configurado pelo projeto.

## Cancelamento assíncrono

Ao cancelar um evento, `Event.cancel()` registra o evento de dominio `EventCancelled`. O adapter `EventDatabaseRepository` grava esse evento na outbox; `OutboxRelay` publica o JSON na fila; `ConsumerQueueGateway` roteia o tipo `event.cancelled` para `CancelEventTicketsUseCase`, que busca os ingressos pelo evento e chama `Ticket.cancel()`, deixando todos em `CANCELLED` de forma idempotente.
