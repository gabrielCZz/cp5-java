# produtos-ms

Microservico de produtos da entrega do CP5 de Java Advanced, mantendo o mesmo padrao arquitetural adotado em `vendas-ms`.

## Integrantes

- Gabriel Cruz Ferreira - RM559613
- Kaua Ferreira dos Santos - RM560992
- Vinicius da Silva Bitu - RM560227

## Visao geral

O `produtos-ms` e responsavel pelo cadastro e gerenciamento de produtos, com autenticacao via GitHub OAuth2, controle de acesso por roles em banco de dados, persistencia em MySQL com Flyway e interface web com Thymeleaf.

Cada produto possui:

- codigo identificador `UUID`
- nome
- descricao
- preco unitario
- categoria

## Tecnologias utilizadas

- Java 21
- Spring Boot 3.4.4
- Spring Web
- Spring Data JPA
- Spring Security OAuth2 Client
- Thymeleaf
- Flyway
- Spring Boot Actuator
- ActiveMQ / JMS
- Micrometer Tracing com Zipkin
- MySQL 8
- Docker Compose
- Maven Wrapper

## Funcionalidades

- login com conta GitHub
- listagem de produtos
- cadastro de produto
- edicao de produto no mesmo formulario de cadastro
- exclusao de produto com confirmacao no frontend
- internacionalizacao em portugues e ingles
- controle de acesso com `ROLE_PRODUTO`
- criacao de eventos de produto via Outbox Pattern
- metricas e tracing para observabilidade

## Controle de acesso

- usuarios autenticados podem acessar a listagem de produtos
- cadastro, edicao, detalhamento e exclusao exigem `ROLE_PRODUTO`
- a role e controlada no banco de dados

Migrations iniciais ja incluem acesso para:

- `tiago-ferrer`
- `gabrielCZz`

## Estrutura do projeto

```text
produtos-ms
|-- src/main/java/br/com/fiap/produtosms
|   |-- configs
|   |-- controller
|   |-- dto
|   |-- entities
|   |-- jobs
|   |-- repositories
|   |-- service
|   `-- utils
|-- src/main/resources
|   |-- db/migration
|   |-- static
|   `-- templates
|-- compose.yaml
|-- pom.xml
`-- README.md
```

## Pre-requisitos

- Java 21
- Docker Desktop
- Git

## Configuracao local

O projeto le variaveis de ambiente a partir de um arquivo `.env` local, que nao deve ser versionado.

1. Crie o arquivo `.env` na raiz do projeto com base no `.env.example`.
2. Preencha as credenciais de banco e OAuth.

Exemplo:

```properties
PRODUTOS_MS_DB_HOST=localhost
PRODUTOS_MS_DB_PORT=3307
PRODUTOS_MS_DB_NAME=produtosdb
PRODUTOS_MS_DB_USER=root
PRODUTOS_MS_DB_PASSWORD=sua_senha
OUATH_PRODUTOS_MS_CLIENT_ID_GIT=seu_client_id
OUATH_PRODUTOS_MS_SECRET_ID_GIT=seu_client_secret
```

## Configuracao do OAuth no GitHub

Crie um OAuth App no GitHub com os seguintes valores:

- `Application name`: `produtos-ms`
- `Homepage URL`: `http://localhost:8082`
- `Authorization callback URL`: `http://localhost:8082/login/oauth2/code/github`

As credenciais geradas devem ser colocadas no `.env`.

## Como executar

1. Suba o banco de dados:

```powershell
docker compose up -d
```

2. Inicie a aplicacao:

```powershell
./mvnw.cmd spring-boot:run
```

3. Acesse:

- aplicacao: `http://localhost:8082`
- MySQL: `localhost:3307`

## Como executar os testes

Com o MySQL em execucao:

```powershell
./mvnw.cmd test
```

## Migrations

As migrations Flyway criam:

- tabela `produto`
- tabela `usuario`
- tabela `usuarios_roles`
- tabela `outbox_event`
- seed inicial de usuarios com `ROLE_PRODUTO`

## Observabilidade

O servico expoe:

- `/actuator/health`
- `/actuator/info`
- `/actuator/metrics`
- `/actuator/metrics/produtos.salvos.total`
- `/actuator/httpexchanges`

Ao salvar um produto, o servico:

- registra logs com `traceId` e `spanId`
- cria um `OutboxEvent` na mesma transacao
- publica o evento na fila `produto.queue`
- propaga o contexto de trace ate o consumidor no `vendas-ms`

## Endpoints principais

- `GET /` - pagina inicial
- `GET /produtos` - listagem de produtos
- `GET /produtos/novo` - inicia o fluxo de cadastro
- `GET /produtos/detalhe/{codigo}` - detalhamento e edicao
- `POST /produtos/save` - gravacao do produto
- `DELETE /produtos/{codigo}` - exclusao do produto

## Banco de dados

Para inspecionar o banco manualmente, use o MySQL Workbench ou outro cliente com:

- host: `127.0.0.1`
- porta: `3307`
- usuario: `root`
- senha: valor definido em `PRODUTOS_MS_DB_PASSWORD`

