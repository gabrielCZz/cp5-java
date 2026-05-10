# produtos-ms

Microserviço de produtos desenvolvido para o CP4 de Java, seguindo o mesmo padrão arquitetural adotado em `vendas-ms`.

## Integrantes

- Gabriel Cruz Ferreira - RM559613
- Kauã Ferreira dos Santos - RM560992
- Vinicius da Silva Bitú - RM560227

## Visão geral

O `produtos-ms` é responsável pelo cadastro e gerenciamento de produtos, com autenticação via GitHub OAuth2, controle de acesso por roles em banco de dados, persistência em MySQL com Flyway e interface web com Thymeleaf.

Cada produto possui:

- código identificador `UUID`
- nome
- descrição
- preço unitário
- categoria

## Tecnologias utilizadas

- Java 21
- Spring Boot 3.4.4
- Spring Web
- Spring Data JPA
- Spring Security OAuth2 Client
- Thymeleaf
- Flyway
- MySQL 8
- Docker Compose
- Maven Wrapper

## Funcionalidades

- login com conta GitHub
- listagem de produtos
- cadastro de produto
- edição de produto no mesmo formulário de cadastro
- exclusão de produto com confirmação no frontend
- internacionalização em português e inglês
- controle de acesso com `ROLE_PRODUTO`

## Controle de acesso

- usuários autenticados podem acessar a listagem de produtos
- cadastro, edição, detalhamento e exclusão exigem `ROLE_PRODUTO`
- a role é controlada no banco de dados

Migrations iniciais já incluem acesso para:

- `tiago-ferrer`
- `gabrielCZz`

## Estrutura do projeto

```text
produtos-ms
├── src/main/java/br/com/fiap/produtosms
│   ├── configs
│   ├── controller
│   ├── dto
│   ├── entities
│   ├── repositories
│   ├── service
│   └── utils
├── src/main/resources
│   ├── db/migration
│   ├── static
│   └── templates
├── compose.yaml
├── pom.xml
└── README.md
```

## Pré-requisitos

- Java 21
- Docker Desktop
- Git

## Configuração local

O projeto lê variáveis de ambiente a partir de um arquivo `.env` local, que não deve ser versionado.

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

## Configuração do OAuth no GitHub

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

2. Inicie a aplicação:

```powershell
./mvnw.cmd spring-boot:run
```

3. Acesse:

- aplicação: `http://localhost:8082`
- MySQL: `localhost:3307`

## Como executar os testes

Com o MySQL em execução:

```powershell
./mvnw.cmd test
```

## Migrations

As migrations Flyway criam:

- tabela `produto`
- tabela `usuario`
- tabela `usuarios_roles`
- seed inicial de usuários com `ROLE_PRODUTO`

## Observações importantes

- o schema do banco é criado apenas via Flyway
- o arquivo `.env` não deve ser commitado
- o arquivo `.env.example` pode ser versionado
- o projeto usa `HiddenHttpMethodFilter` para suportar `DELETE` em formulários Thymeleaf

## Endpoints principais

- `GET /` - página inicial
- `GET /produtos` - listagem de produtos
- `GET /produtos/novo` - inicia o fluxo de cadastro
- `GET /produtos/detalhe/{codigo}` - detalhamento e edição
- `POST /produtos/save` - gravação do produto
- `DELETE /produtos/{codigo}` - exclusão do produto

## Banco de dados

Para inspecionar o banco manualmente, use o MySQL Workbench ou outro cliente com:

- host: `127.0.0.1`
- porta: `3307`
- usuário: `root`
- senha: valor definido em `PRODUTOS_MS_DB_PASSWORD`

## Entrega

O projeto foi estruturado para atender ao CP4 com:


- autenticação com GitHub
- autorização por role no banco
- Thymeleaf com navbar compartilhada
- internacionalização
- migrations automáticas com Flyway
