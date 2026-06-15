# Plataforma de Chatbot de IA para Atendimento Academico

## Resumo

Este workspace reune o projeto completo de um chatbot de IA para uso institucional. A arquitetura foi desenhada para que o frontend fale apenas com o chatbot, o chatbot orquestre a integracao com o ERP academico e a IA, e o ERP concentre autenticacao e dados do aluno.

O resultado e uma solucao em camadas, com contratos claros entre os servicos e separacao entre interface, regra de negocio, dados academicos e processamento generativo.

## Documentacao Por Servico

- [Frontend](./chatbot-institucional-front/README.md)
- [Chatbot](./chatbot/README.md)
- [ERP Academico](./university-erp-service/README.md)
- [API de IA](./ChatIA-API-IA/README.md)

## Arquitetura Geral

```mermaid
flowchart LR
    UI["chatbot-institucional-front<br/>Next.js"] --> BOT["chatbot<br/>Spring Boot WebFlux"]
    BOT --> ERP["university-erp-service<br/>Spring Boot + Security + JPA"]
    BOT --> AI["ChatIA-API-IA<br/>Node.js + Express + Gemini"]
    ERP --> DB["PostgreSQL + Flyway"]
```

## Como a Solucao Funciona

1. O usuario acessa o frontend em Next.js.
2. O frontend envia login e mensagens apenas para o chatbot.
3. O chatbot autentica o aluno no ERP academico.
4. O ERP devolve o contexto academico protegido do estudante.
5. O chatbot guarda a sessao, adiciona o contexto e envia a pergunta para a API de IA.
6. A API de IA consulta o Gemini e devolve a resposta em JSON.
7. O chatbot repassa a resposta ao frontend no contrato esperado pela interface.

Esse desenho evita acesso direto do frontend ao ERP ou a IA e centraliza a integracao em uma unica camada de orquestracao.

## Servicos Do Workspace

### `chatbot-institucional-front`

Frontend em Next.js responsavel por:

- tela de login institucional
- tela de conversa
- armazenamento da `sessionId` no `sessionStorage`
- consumo das rotas internas `/api/auth/login` e `/api/chat/message`
- protecao simples de acesso ao chat quando nao ha sessao

O frontend nao conversa diretamente com o ERP nem com a IA. Ele apenas chama o proprio backend Next, que encaminha as requisicoes para o chatbot.

### `chatbot`

Backend principal da experiencia de chat. Ele e a porta de entrada para o frontend e faz a orquestracao entre ERP e IA.

Responsabilidades:

- receber login do aluno
- autenticar no ERP
- recuperar o contexto academico do estudante
- criar e manter sessao em memoria
- encaminhar a mensagem do usuario para a IA com contexto enriquecido
- devolver a resposta para o frontend

### `university-erp-service`

Servico academico institucional. Ele representa a fonte de verdade do dominio do aluno.

Responsabilidades:

- autenticar aluno por matricula e senha
- emitir `access token` JWT
- rotacionar `refresh token`
- bloquear conta apos tentativas falhas
- expor o contexto academico protegido em `/students/me/context`
- persistir dados com JPA e PostgreSQL
- versionar schema e dados iniciais com Flyway

### `ChatIA-API-IA`

Backend externo de IA em Node.js. Ele recebe a pergunta e o contexto academico, monta o prompt institucional e consulta o Gemini.

Responsabilidades:

- validar o body da requisicao com Zod
- receber `message` e `studentContext`
- montar o prompt da IA
- chamar o Gemini
- devolver a resposta em JSON

## Estrutura Do Workspace

```text
tcc/
|-- README.md
|-- chatbot-institucional-front/
|   |-- src/app/
|   |-- src/components/
|   |-- src/lib/
|   `-- package.json
|-- chatbot/
|   |-- src/main/java/
|   |-- src/main/resources/
|   |-- .mvn/settings.xml
|   `-- pom.xml
|-- university-erp-service/
|   |-- src/main/java/
|   |-- src/main/resources/db/migration/
|   |-- docker-compose.yml
|   `-- pom.xml
`-- ChatIA-API-IA/
    |-- src/
    |-- package.json
    `-- README.md
```

## Portas E Contratos

| Componente | Porta | Papel |
| --- | --- | --- |
| `chatbot-institucional-front` | `3000` | interface do usuario |
| `chatbot` | `8080` | API principal consumida pelo frontend |
| `university-erp-service` | `8081` | autenticacao e contexto academico |
| `ChatIA-API-IA` | `3333` | processamento generativo com Gemini |
| `PostgreSQL` | `5432` | persistencia do ERP |

## Fluxo De Requisicao

### Login

1. O frontend envia `registration` e `password` para `POST /api/auth/login`.
2. A rota interna do Next repassa para `POST /auth/login` do chatbot.
3. O chatbot autentica no ERP e cria uma `sessionId`.
4. O frontend salva a `sessionId` no navegador.

### Chat

1. O frontend envia `sessionId` e `message` para `POST /api/chat/message`.
2. A rota interna do Next encaminha para `POST /chat/message` do chatbot.
3. O chatbot recupera a sessao em memoria.
4. O chatbot monta o payload academico e envia para `POST /api/chat` da IA.
5. A IA responde com `answer`.
6. O chatbot devolve `response` ao frontend.

## Como Rodar O Ambiente

### 1. Subir o banco do ERP

No diretorio [`university-erp-service`](./university-erp-service):

```bash
docker compose up -d
```

### 2. Iniciar o ERP academico

No diretorio [`university-erp-service`](./university-erp-service):

```bash
mvn spring-boot:run
```

### 3. Iniciar a API de IA

No diretorio [`ChatIA-API-IA`](./ChatIA-API-IA):

```bash
npm install
npm run dev
```

### 4. Iniciar o chatbot

No diretorio [`chatbot`](./chatbot):

```bash
mvn -s .mvn/settings.xml spring-boot:run
```

### 5. Iniciar o frontend

No diretorio [`chatbot-institucional-front`](./chatbot-institucional-front):

```bash
npm install
npm run dev
```

## Variaveis E Configuracoes Principais

### Frontend

O frontend usa `CHATBOT_API_BASE_URL` nas rotas internas do Next para apontar para o chatbot.

### Chatbot

Configuracoes principais em `src/main/resources/application.yml`:

- porta `8080`
- backend ERP em `http://localhost:8081`
- backend de IA em `http://localhost:3333`

### ERP

Configuracoes principais em `src/main/resources/application.yml`:

- porta `8081`
- PostgreSQL em `jdbc:postgresql://localhost:5432/university_erp`
- `JWT_SECRET`
- `ALLOWED_ORIGIN`

### IA

Configuracoes principais em `.env`:

- `PORT=3333`
- `GEMINI_API_KEY`
- `GEMINI_MODEL`
- `NODE_ENV`

## Dados De Teste

O ERP vem com migrations e dados seedados para demonstracao. A senha base informada no projeto e `senha`, e ha matriculas de exemplo como:

- `2310000`
- `2410002`
- `2210004`
- `2110006`
- `2510008`
- `2010010`

## Objetivo Da Arquitetura

O projeto foi organizado para mostrar um fluxo profissional de chatbot institucional:

- o frontend fica simples e focado em experiencia de uso
- o chatbot funciona como orquestrador central
- o ERP preserva autenticacao e contexto academico
- a IA recebe apenas o que precisa para responder bem

Essa separacao facilita manutencao, evolucao, testes e apresentacao academica do sistema.
