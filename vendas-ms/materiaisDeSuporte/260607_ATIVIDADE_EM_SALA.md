# Construção de um MCP Server com Spring AI

## Objetivo

Desenvolver um servidor MCP (*Model Context Protocol*) utilizando:

- Java 21+
- Spring Boot
- Spring AI MCP

O servidor deverá disponibilizar **3 tools** que consumam uma **API pública gratuita online**.

O objetivo da atividade é compreender:

- funcionamento do protocolo MCP
- criação de tools para LLMs
- integração com APIs REST
- uso do Spring AI
- serialização JSON
- arquitetura de integração entre IA e serviços externos

---

# Tema da Atividade

## MCP: “Dev Utility Server”

O servidor fornecerá utilidades simples para consulta de dados públicos.

---

# API Utilizada

## JSONPlaceholder

API pública gratuita:

- https://jsonplaceholder.typicode.com

Documentação:

- https://jsonplaceholder.typicode.com/guide/

---

# Tecnologias Obrigatórias

O projeto obrigatoriamente deverá utilizar:

- Java 21+
- Spring Boot 3+
- Spring AI
- Spring AI MCP Server
- Maven

---

# Dependências Esperadas

Exemplo de dependências Maven:

```xml
<dependencies>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.ai</groupId>
        <artifactId>spring-ai-starter-mcp-server-webmvc</artifactId>
    </dependency>

    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>

</dependencies>
```

Documentação oficial:

- https://docs.spring.io/spring-ai/reference/api/mcp/mcp-server-boot-starter-docs.html

---

# Estrutura Esperada do Projeto

```text
mcp-dev-server/
│
├── src/main/java/
│   ├── controller/
│   ├── tools/
│   ├── service/
│   ├── dto/
│   └── config/
│
├── src/main/resources/
│   └── application.yml
│
├── pom.xml
└── README.md
```

---

# Requisitos Gerais

O projeto deve:

- implementar um MCP Server funcional
- possuir exatamente 3 tools
- consumir API REST externa
- retornar JSON estruturado
- utilizar WebClient ou RestClient
- possuir tratamento básico de erros
- possuir README explicando execução
- executar localmente

---

# Tool 1 — Buscar Usuário

## Nome

```text
get_user
```

## Objetivo

Buscar informações de um usuário pelo ID.

---

## Entrada

```json
{
  "userId": 1
}
```

---

## Endpoint Consumido

```text
GET https://jsonplaceholder.typicode.com/users/{id}
```

---

## Resposta Esperada

```json
{
  "id": 1,
  "name": "Leanne Graham",
  "email": "leanne@example.com",
  "city": "Gwenborough"
}
```

---

# Tool 2 — Listar Posts do Usuário

## Nome

```text
get_user_posts
```

## Objetivo

Listar posts criados por um usuário.

---

## Entrada

```json
{
  "userId": 1
}
```

---

## Endpoint Consumido

```text
GET https://jsonplaceholder.typicode.com/posts?userId={id}
```

---

## Resposta Esperada

```json
[
  {
    "id": 1,
    "title": "Post exemplo"
  }
]
```

---

# Tool 3 — Buscar Comentários de um Post

## Nome

```text
get_post_comments
```

## Objetivo

Listar comentários de um post específico.

---

## Entrada

```json
{
  "postId": 1
}
```

---

## Endpoint Consumido

```text
GET https://jsonplaceholder.typicode.com/comments?postId={id}
```

---

## Resposta Esperada

```json
[
  {
    "email": "user@test.com",
    "body": "Excelente post!"
  }
]
```

---

# Requisitos Técnicos do MCP

O servidor deverá:

- registrar as tools corretamente
- expor metadados das tools
- validar entradas
- retornar erros padronizados
- responder utilizando JSON

---

# Exemplo de Registro de Tool

```java
@Tool(description = "Busca um usuário pelo ID")
public UserResponse getUser(Integer userId) {
    ...
}
```

---

# Tratamento de Erros

O projeto deverá tratar:

- usuário inexistente
- parâmetros inválidos
- timeout da API
- falha de conexão
- erros HTTP externos

---

# Exemplo de Fluxo Esperado

## Fluxo da Tool `get_user`

```text
LLM
 ↓
MCP Tool
 ↓
Service Spring
 ↓
JSONPlaceholder API
 ↓
Resposta JSON
 ↓
LLM
```

---

# README Obrigatório

O README deve conter:

## Instalação

```bash
mvn clean install
```

---

## Execução

```bash
mvn spring-boot:run
```

---

## Exemplo de chamada das tools

Exemplos de entrada e saída.

---

## Explicação da arquitetura

Breve explicação das camadas do projeto.



# Resultado Esperado

Ao final da atividade o aluno deverá compreender:

- como construir um MCP Server real
- como registrar tools no Spring AI
- como integrar LLMs com APIs REST
- como estruturar aplicações orientadas a IA
- como funciona comunicação tool-based em modelos generativos
