# ChatIA-API-IA

API de IA do projeto de chatbot institucional. Este servico recebe a mensagem do aluno junto com o contexto academico, valida a requisicao, monta o prompt e consulta o Gemini para gerar a resposta.

## Papel Na Arquitetura

Este backend e consumido pelo `chatbot`, nao pelo frontend.

Fluxo:

1. o frontend envia a mensagem ao chatbot
2. o chatbot adiciona o contexto academico do aluno
3. o chatbot chama esta API
4. esta API consulta o Gemini
5. a resposta volta para o chatbot e depois para o frontend

## Tecnologias

- Node.js
- Express 5
- TypeScript
- Zod
- Google GenAI SDK
- Helmet
- CORS
- Morgan

## Estrutura Principal

```text
src/
├── app.ts
├── server.ts
├── config/
├── controllers/
├── middlewares/
├── prompts/
├── routes/
├── schemas/
├── services/
├── types/
└── utils/
```

## Endpoints

### `GET /health`

Retorna o status basico da aplicacao.

### `POST /api/chat`

Recebe:

```json
{
  "message": "Quantas faltas ainda posso ter em Banco de Dados?",
  "studentContext": {
    "registration": "2310000",
    "fullName": "Joao Silva",
    "course": {
      "name": "Ciencia da Computacao",
      "currentSemester": 3,
      "requiredOptionalCredits": 12,
      "completedOptionalCredits": 4
    },
    "subjects": [
      {
        "name": "Banco de Dados",
        "teacher": "Carlos Mendes",
        "workloadHours": 72,
        "minimumAttendancePercentage": 75,
        "currentAttendancePercentage": 78,
        "absencesInHours": 10,
        "classDurationMinutes": 100
      }
    ]
  }
}
```

Retorna:

```json
{
  "answer": "Texto da resposta gerada pela IA."
}
```

## Validacao Do Body

A requisicao e validada com Zod. O body precisa conter:

- `message`
- `studentContext.registration`
- `studentContext.fullName`
- `studentContext.course`
- `studentContext.subjects`

## Variaveis De Ambiente

Crie o arquivo `.env` com:

```env
PORT=3333
GEMINI_API_KEY=sua_chave_real_aqui
GEMINI_MODEL=gemini-3-flash-preview
NODE_ENV=development
```

## Como Executar

1. Instale as dependencias:

```bash
npm install
```

2. Execute em desenvolvimento:

```bash
npm run dev
```

3. Gere build para producao:

```bash
npm run build
```

4. Inicie em producao:

```bash
npm start
```

## Observacoes Tecnicas

- A API nao autentica usuario.
- A API nao acessa banco de dados.
- A API nao possui frontend.
- A API nao faz streaming de resposta.
- A aplicacao responde em JSON e retorna erros padronizados.

