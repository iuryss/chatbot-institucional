# Chatbot

Servico principal do projeto de chatbot de IA. Esta aplicacao recebe o frontend, autentica o aluno no ERP academico, mantem a sessao da conversa e encaminha mensagens para o backend de IA com o contexto do estudante.

## Papel Na Arquitetura

O `chatbot` e a camada intermediaria entre a interface web e os servicos de dominio:

- recebe login e mensagens do frontend
- conversa com o `university-erp-service` para autenticar e obter contexto academico
- chama o `ChatIA-API-IA` para gerar a resposta
- devolve ao frontend um contrato simples e estavel

O frontend nao deve chamar o ERP nem a IA diretamente.

## Tecnologias

- Java 17
- Spring Boot 3.3.5
- Spring WebFlux
- WebClient
- Bean Validation
- Actuator
- Sessao em memoria com `ConcurrentHashMap`

## Estrutura Principal

```text
src/main/java/com/example/universitychatbot/
├── client/
├── config/
├── controller/
├── domain/
├── dto/
├── exception/
├── service/
└── session/
```

## Fluxo Da Aplicacao

### Login

1. O frontend envia `registration` e `password` para `POST /auth/login`.
2. O chatbot repassa as credenciais para o ERP em `POST /auth/login`.
3. O ERP valida o aluno e retorna o contexto academico.
4. O chatbot cria uma `sessionId` e guarda a sessao em memoria.
5. A `sessionId` e devolvida ao frontend.

### Mensagem

1. O frontend envia `sessionId` e `message` para `POST /chat/message`.
2. O chatbot recupera a sessao.
3. A mensagem do aluno e adicionada ao historico.
4. O chatbot monta o payload academico esperado pela IA.
5. O chatbot chama `POST http://localhost:3333/api/chat`.
6. A resposta volta para o frontend como `response`.

## Endpoints

### `POST /auth/login`

Body:

```json
{
  "registration": "2310000",
  "password": "senha"
}
```

Resposta:

```json
{
  "sessionId": "uuid-da-sessao"
}
```

### `POST /chat/message`

Body:

```json
{
  "sessionId": "uuid-da-sessao",
  "message": "Como esta minha frequencia?"
}
```

Resposta:

```json
{
  "response": "..."
}
```

## Integracoes Externas

### ERP Academico

- base URL padrao: `http://localhost:8081`
- endpoints usados:
  - `POST /auth/login`
  - `GET /students/me/context`

### Backend De IA

- base URL padrao: `http://localhost:3333`
- endpoint usado:
  - `POST /api/chat`

## Contrato Enviado Para A IA

O chatbot envia um payload com:

- `message`
- `studentContext`

O contexto inclui:

- matricula
- nome completo
- curso
- semestre
- creditos optativos
- lista de disciplinas
- frequencia, faltas e carga horaria

## Configuracao

Arquivo principal: [`src/main/resources/application.yml`](./src/main/resources/application.yml)

Valores mais importantes:

- porta `8080`
- ERP em `http://localhost:8081`
- IA em `http://localhost:3333`

## Como Executar

1. Suba o ERP academico.
2. Garanta que o backend de IA esteja rodando.
3. Execute:

```bash
mvn -s .mvn/settings.xml spring-boot:run
```

O arquivo `.mvn/settings.xml` aponta o repositorio Maven para `.m2/repository` dentro do proprio projeto, o que ajuda no ambiente Windows.

## Observacoes Tecnicas

- As sessoes ficam apenas em memoria nesta versao.
- O erro de IA vazia e tratado como falha de servico.
- O backend expoe `health`, `info` e `metrics` via Actuator.
