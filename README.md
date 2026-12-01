# Backend - Doces com Amor

API REST do sistema de gerenciamento da doceria **Doces com Amor**, desenvolvida com Java e Spring Boot.

## Tecnologias

- Java 17
- Spring Boot
- Spring Security e JWT
- Spring Data JPA
- MySQL
- Swagger/OpenAPI
- RabbitMQ
- Redis (cache de consultas)

## Requisitos

Antes de executar o projeto, certifique-se de ter instalado:

- Java 17 ou superior
- MySQL 8

O projeto inclui o Maven Wrapper, portanto não é necessário instalar o Maven globalmente.

## Configuração

Crie o banco e o usuário local utilizando os scripts do repositório `Banco-de-Dados`. A configuração padrão espera:

```text
Banco: doces_com_amor
Usuário: docescomamor
Porta: 3306
```

Para ambientes externos, configure as variáveis:

```text
JWT_SECRET
JWT_VALIDITY
```

A publicação de comandos de calendário no RabbitMQ pode ser configurada pelas variáveis:

```text
SPRING_RABBITMQ_HOST
SPRING_RABBITMQ_PORT
SPRING_RABBITMQ_USERNAME
SPRING_RABBITMQ_PASSWORD
```

O cache de consultas do dashboard e da listagem inicial de pedidos usa Redis, configurável por:

```text
REDIS_HOST (padrão: localhost)
REDIS_PORT (padrão: 6379)
REDIS_PASSWORD (opcional)
CACHE_TTL_SECONDS (padrão: 300)
```

Para subir um Redis local com Docker:

```bash
docker run -d --name redis-doces-com-amor -p 6379:6379 redis:7-alpine
```

Sem Redis disponível, a API continua funcionando e consulta o MySQL diretamente; a falha é registrada em log.

## Executando o projeto

No Windows:

```bash
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
./mvnw spring-boot:run
```

A API será disponibilizada em:

```text
http://localhost:8080
```

Documentação Swagger:

```text
http://localhost:8080/swagger-ui/index.html
```

## Funcionalidades principais

- Autenticação administrativa com JWT em cookie HttpOnly
- Gestão de clientes e endereços
- Cadastro, edição, status, cancelamento e reagendamento de pedidos
- Publicação de comandos de calendário no RabbitMQ
- Relatórios para a Dashboard

## Testes

```bash
.\mvnw.cmd test
```

Os testes utilizam banco H2 em memória e não dependem do MySQL local.

## Estrutura básica

```text
src/main/java/.../
├── Config/
├── controller/
├── dto/
├── mapper/
├── model/
├── repository/
└── service/
```
