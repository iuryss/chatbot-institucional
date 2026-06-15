# University ERP Service

Servico academico que representa a fonte de verdade do aluno dentro da arquitetura do chatbot. Ele autentica o estudante, gera tokens, protege o contexto academico e persiste os dados em PostgreSQL.

## Papel Na Arquitetura

Este servico nao conversa com o frontend diretamente. Ele atende o `chatbot`, que atua como camada intermediaria da plataforma.

Responsabilidades:

- autenticar o aluno por matricula e senha
- emitir JWT de acesso
- rotacionar refresh token
- bloquear conta apos falhas consecutivas
- expor apenas o contexto necessario em `/students/me/context`
- manter schema e seed sob Flyway

## Tecnologias

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Security
- Spring Data JPA
- Flyway
- PostgreSQL
- JWT com HS256

## Estrutura Principal

```text
src/main/java/com/example/universityerp/
├── config/
├── controller/
├── domain/
├── dto/
├── repository/
├── security/
└── service/
```

## Fluxo De Autenticacao

1. O chatbot envia `registration` e `password` para `POST /auth/login`.
2. O servico valida as credenciais.
3. Se houver falhas repetidas, a conta e bloqueada por 15 minutos.
4. Em caso de sucesso, o ERP retorna `accessToken`, `expiresIn` e `refreshToken`.
5. O chatbot usa o `accessToken` para buscar o contexto academico em `GET /students/me/context`.

## Endpoints

### `POST /auth/login`

Retorna:

```json
{
  "accessToken": "jwt",
  "expiresIn": 900,
  "refreshToken": "token-rotativo"
}
```

### `POST /auth/refresh`

Troca um refresh token valido por novos tokens.

### `GET /students/me/context`

Retorna o contexto academico do aluno autenticado.

## Banco De Dados

Por padrao o servico usa:

```text
jdbc:postgresql://localhost:5432/university_erp
```

Suba o banco com:

```bash
docker compose up -d
```

## Variaveis Principais

Arquivo: [`src/main/resources/application.yml`](./src/main/resources/application.yml)

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `JWT_SECRET`
- `ALLOWED_ORIGIN`

## Migrations

O banco e criado e populado por Flyway:

- `V1__create_academic_schema.sql`
- `V2__seed_academic_catalog.sql`
- `V3__seed_students_and_enrollments.sql`
- `V4__seed_student_subjects.sql`

## Credenciais De Teste

Senha seedada:

- `senha`

Exemplos de matricula:

- `2310000`
- `2410002`
- `2210004`
- `2110006`
- `2510008`
- `2010010`

## Como Executar

1. Suba o PostgreSQL com `docker compose up -d`.
2. Execute a aplicacao:

```bash
mvn spring-boot:run
```

O servico sobe por padrao em `http://localhost:8081`.

## Observacoes Tecnicas

- `ddl-auto` esta em `validate`.
- O login retorna erro generico para nao vazar informacoes sobre a conta.
- Refresh token e armazenado como hash.
- O endpoint de contexto retorna apenas o necessario para o chatbot.

