# Documentação da API iFome

## 1. Introdução

Este documento detalha a arquitetura, implementação e uso da API REST do projeto iFome. A API foi desenvolvida utilizando Spring Boot 3.3.1, Java 21, e PostgreSQL como banco de dados. O projeto segue o princípio API First, com contratos de endpoints definidos via Swagger/OpenAPI. A validação de login é customizada, sem o uso do Spring Security.

## 2. Arquitetura

A arquitetura da aplicação segue o padrão MVC (Model-View-Controller), com uma clara separação de responsabilidades:

- **Model**: Contém as entidades de domínio (Usuario, Endereco) e os DTOs (Data Transfer Objects) para comunicação entre as camadas.
- **Repository**: Interfaces que estendem `JpaRepository` para acesso e manipulação de dados no banco de dados.
- **Service**: Camada de lógica de negócios, onde são implementadas as regras de negócio e a orquestração das operações de persistência.
- **Controller**: Camada de apresentação, responsável por expor os endpoints REST e lidar com as requisições HTTP.

## 3. Componentes e Tecnologias

- **Spring Boot 3.3.1**: Framework para desenvolvimento rápido de aplicações Java.
- **Java 21**: Linguagem de programação.
- **Spring Data JPA**: Para persistência de dados e interação com o banco de dados.
- **PostgreSQL**: Banco de dados relacional.
- **Lombok**: Para reduzir o código boilerplate (getters, setters, construtores, etc.).
- **Spring Boot Starter Validation**: Para validação de dados de entrada.
- **Springdoc OpenAPI UI**: Para geração automática da documentação da API (Swagger UI).
- **Docker e Docker Compose**: Para conteinerização da aplicação e do banco de dados.

## 4. Estrutura do Projeto

O projeto está organizado na estrutura de pacotes `br.com.fiap.ifome`:

```
src/main/java/br/com/fiap/ifome/
├── config/
│   └── OpenApiConfig.java
├── controller/
│   ├── LoginController.java
│   └── UsuarioController.java
├── dto/
│   ├── LoginDTO.java
│   ├── TrocaSenhaDTO.java
│   ├── UsuarioAtualizacaoDTO.java
│   └── UsuarioCriacaoDTO.java
├── model/
│   ├── Endereco.java
│   └── Usuario.java
├── repository/
│   ├── EnderecoRepository.java
│   └── UsuarioRepository.java
└── service/
    ├── EnderecoService.java
    └── UsuarioService.java
```

## 5. Entidades

### 5.1. `Usuario`

Representa um usuário no sistema, podendo ser `CLIENTE` ou `ADMINISTRADOR`.

- `id` (Long): Identificador único (gerado automaticamente).
- `nome` (String): Nome completo do usuário.
- `email` (String): Endereço de e-mail do usuário (único).
- `login` (String): Nome de usuário para login (único).
- `senha` (String): Senha do usuário.
- `administrador` (boolean): Representando o tipo de usuário (`CLIENTE` ou `ADMINISTRADOR`).
- `dataUltimaAlteracao` (Date): Data da última alteração da senha ou dados do usuário.
- `endereco` (Endereco): Objeto `Endereco` associado ao usuário (relacionamento One-to-One).

### 5.2. `Endereco`

Representa o endereço de um usuário.

- `id` (Long): Identificador único (gerado automaticamente).
- `endereco` (String): Nome da rua/avenida.
- `numero` (String): Número do imóvel.
- `complemento` (String): Complemento (ex: apartamento, bloco).
- `bairro` (String): Bairro.
- `cidade` (String): Cidade.
- `estado` (String): Estado (UF).
- `cep` (String): Código de Endereçamento Postal.

## 6. Endpoints da API

A API expõe os seguintes endpoints:

### 6.1. Usuários (`/usuarios`)

- **`POST /usuarios`**: Cria um novo usuário.
  - **Request Body**: `UsuarioCriacaoDTO`
  - **Response**: `Usuario` (HTTP 201 Created)

- **`GET /usuarios`**: Lista todos os usuários cadastrados.
  - **Response**: Lista de `Usuario` (HTTP 200 OK)

- **`GET /usuarios/{id}`**: Busca um usuário pelo ID.
  - **Response**: `Usuario` (HTTP 200 OK) ou HTTP 404 Not Found

- **`PUT /usuarios/{id}`**: Atualiza os dados de um usuário existente.
  - **Request Body**: `UsuarioAtualizacaoDTO`
  - **Response**: `Usuario` (HTTP 200 OK) ou HTTP 404 Not Found

- **`DELETE /usuarios/{id}`**: Deleta um usuário pelo ID.
  - **Response**: HTTP 204 No Content ou HTTP 404 Not Found

- **`POST /usuarios/{id}/troca-senha`**: Realiza a troca de senha de um usuário.
  - **Request Body**: `TrocaSenhaDTO`
  - **Response**: Mensagem de sucesso (HTTP 200 OK) ou HTTP 400 Bad Request / HTTP 401 Unauthorized / HTTP 404 Not Found

### 6.2. Login (`/login`)

- **`POST /login`**: Realiza a validação de login de um usuário.
  - **Request Body**: `LoginDTO`
  - **Response**: Mensagem de sucesso (HTTP 200 OK) ou HTTP 401 Unauthorized

## 7. Configuração e Execução

### 7.1. Pré-requisitos

- Docker e Docker Compose instalados.
- Maven (opcional, para execução local sem Docker).
- Java 21 (opcional, para execução local sem Docker).

### 7.2. Execução com Docker Compose

1. Navegue até o diretório raiz do projeto (`iFome`).
2. Crie o arquivo `.env` na raiz do projeto com as credenciais do banco de dados:
   ```
   DB_USERNAME=ifome_user
   DB_PASSWORD=ifome_password
   ```
3. Execute o comando para construir e iniciar os serviços:
   ```bash
   docker-compose up --build
   ```

   A aplicação estará disponível em `http://localhost:8080` e a documentação Swagger UI em `http://localhost:8080/swagger-ui.html`.

### 7.3. Execução Local (sem Docker)

1. Certifique-se de ter o Java 21 e Maven instalados.
2. Configure as propriedades do banco de dados no arquivo `src/main/resources/application.properties`:
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/ifome_db
   spring.datasource.username=ifome_user
   spring.datasource.password=ifome_password
   ```
   (Certifique-se de que um servidor PostgreSQL esteja rodando localmente com as credenciais e banco de dados configurados).
3. Navegue até o diretório `iFome/iFome` (onde está o `pom.xml`).
4. Execute a aplicação:
   ```bash
   mvn spring-boot:run
   ```

## 8. Boas Práticas Implementadas

- **Segurança**: Não trafegar e-mail/senha na URL. Mensagens de erro genéricas para login/senha inválidos.
- **Validação**: Uso de `@Valid` e anotações de validação (`@NotBlank`, `@Email`, `@Size`) nos DTOs.
- **API First**: Design da API antes da implementação, com documentação Swagger.
- **Docker Multi-stage Build**: Otimização do tamanho da imagem Docker final.
- **Variáveis de Ambiente**: Configuração de credenciais sensíveis via `.env` e variáveis de ambiente no Docker Compose.
- **Health Check**: Configuração de health checks para a aplicação e o banco de dados no Docker Compose.
- **Organização do Código**: Padrão MVC, separação de responsabilidades.

## 9. Collection de Testes (Postman)

Um arquivo `iFome API Collection.postman_collection.json` e um arquivo `iFome Environment.postman_environment.json` foram gerados no diretório postman, contendo exemplos de requisições para todos os endpoints da API, incluindo casos de sucesso e falha. Você pode importá-lo no Postman para testar a API.
https://.postman.co/workspace/Portf%C3%B3lio~33454d05-ddab-449c-b60f-0fb4506a515d/collection/2641780-83ff2014-2e41-4bf8-b895-5048a96346ab?action=share&creator=2641780&active-environment=2641780-3852e4f8-dbbb-4097-9fb3-1a2a53b23746
https://.postman.co/workspace/Portf%C3%B3lio~33454d05-ddab-449c-b60f-0fb4506a515d/environment/2641780-3852e4f8-dbbb-4097-9fb3-1a2a53b23746?action=share&creator=2641780&active-environment=2641780-3852e4f8-dbbb-4097-9fb3-1a2a53b23746

## 10. Link do Repositório (Exemplo)

https://github.com/ThiagoTBR/iFome.git

## 11. Considerações Finais

Esta API fornece uma base sólida para o projeto iFome, com funcionalidades essenciais de gerenciamento de usuários e autenticação. Para um ambiente de produção, recomenda-se aprimorar a segurança da senha (criptografia forte, como BCrypt), implementar autenticação baseada em tokens (JWT) e adicionar tratamento de erros mais robusto.

