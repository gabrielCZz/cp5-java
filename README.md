# CP5 Java

Implementacao do CP5 de Java Advanced com os microsservicos `produtos-ms` e `vendas-ms`.

## Visao geral

O fluxo implementado neste repositorio cobre:

- observabilidade no `produtos-ms` com logs, metricas e tracing
- publicacao assincrona de eventos de produto via Outbox Pattern
- consumo da fila `produto.queue` no `vendas-ms`
- propagacao de `traceId` do HTTP no `produtos-ms` ate o consumer JMS no `vendas-ms`

## Estrutura

```text
cp5-java/
|-- produtos-ms/
|-- vendas-ms/
`-- evidencias/
```

## Configuracao local

### `produtos-ms`

1. Crie `produtos-ms/.env` a partir de `produtos-ms/.env.example`.
2. Preencha as credenciais do banco e do OAuth do GitHub.

### `vendas-ms`

1. Crie `vendas-ms/.env` a partir de `vendas-ms/.env.example`.
2. Preencha as credenciais do OAuth do GitHub.

## Como executar

1. Suba os containers do `vendas-ms`:

```powershell
cd vendas-ms
docker compose up -d
```

2. Suba os containers do `produtos-ms`:

```powershell
cd ../produtos-ms
docker compose up -d
```

3. Inicie o `vendas-ms`:

```powershell
cd ../vendas-ms
./mvnw.cmd spring-boot:run
```

4. Inicie o `produtos-ms`:

```powershell
cd ../produtos-ms
./mvnw.cmd spring-boot:run
```

## Endpoints relevantes

### `produtos-ms`

- [Health](./produtos-ms) `http://localhost:8082/actuator/health`
- [Metrics](./produtos-ms) `http://localhost:8082/actuator/metrics`
- [Metrica customizada](./produtos-ms) `http://localhost:8082/actuator/metrics/produtos.salvos.total`
- [HTTP exchanges](./produtos-ms) `http://localhost:8082/actuator/httpexchanges`

### `vendas-ms`

- aplicacao: `http://localhost:8080`
- Zipkin: `http://localhost:9411`
- ActiveMQ: `http://localhost:8161`

## Fluxo esperado

1. Um produto e salvo ou editado no `produtos-ms`.
2. O `produtos-ms` grava um `OutboxEvent` na mesma transacao.
3. O `OutBoxJob` publica o payload `{"codigo":"..."}` na fila `produto.queue`.
4. Os headers B3 de tracing sao propagados nas propriedades JMS.
5. O `vendas-ms` consome a mensagem, restaura o contexto de trace e registra o recebimento em log.

## Evidencias

As evidencias desta entrega estao em:

- [evidencias/zipkin-trace-produto.png](./evidencias/zipkin-trace-produto.png)
- [evidencias/zipkin-trace-produto-2.png](./evidencias/zipkin-trace-produto-2.png)

Os prints mostram o fluxo completo no mesmo `traceId`, incluindo:

- span HTTP de salvamento no `produtos-ms`
- span do job de publicacao do `produtos-ms`
- span do consumidor no `vendas-ms`
- mesmo `traceId` nos tres spans
