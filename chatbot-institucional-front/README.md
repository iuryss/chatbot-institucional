# Chatbot Institucional Front

Interface web do projeto de chatbot de IA. Este frontend em Next.js faz login, abre a tela de conversa e consome somente as rotas internas do proprio projeto, que por sua vez encaminham as requisicoes para o backend `chatbot`.

## Papel Na Arquitetura

O frontend nao conversa direto com o ERP nem com a API de IA.

Fluxo:

1. o usuario faz login na interface
2. a pagina chama `POST /api/auth/login`
3. a rota interna repassa para o backend `chatbot`
4. a `sessionId` e salva no `sessionStorage`
5. a pagina de chat chama `POST /api/chat/message`
6. a rota interna encaminha para o backend `chatbot`

## Tecnologias

- Next.js 16
- React 19
- TypeScript
- Tailwind CSS 4
- Radix UI
- Lucide React

## Estrutura Principal

```text
src/
├── app/
│   ├── api/
│   ├── chat/
│   ├── globals.css
│   ├── layout.tsx
│   └── page.tsx
├── components/
└── lib/
```

## Telas Principais

### Login

Arquivo principal: [`src/app/page.tsx`](./src/app/page.tsx)

- recebe matricula e senha
- chama a rota interna `/api/auth/login`
- grava a `sessionId` no `sessionStorage`
- redireciona para `/chat` apos autenticar

### Chat

Arquivo principal: [`src/app/chat/page.tsx`](./src/app/chat/page.tsx)

- verifica se existe sessao salva
- bloqueia acesso sem login
- renderiza o componente de chat

### Chat Screen

Arquivo principal: [`src/components/chat-screen.tsx`](./src/components/chat-screen.tsx)

- exibe historico de mensagens
- envia mensagens para a rota interna `/api/chat/message`
- mostra respostas do backend
- trata erros de sessao e indisponibilidade

## Rotas Internas Do Next

### `POST /api/auth/login`

Encaminha login para o backend `chatbot`.

### `POST /api/chat/message`

Encaminha mensagens do usuario para o backend `chatbot`.

Essas rotas usam `CHATBOT_API_BASE_URL` para apontar ao backend correto.

## Variavel De Ambiente

Crie o `.env.local` com:

```env
CHATBOT_API_BASE_URL=http://localhost:8080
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

3. Abra:

```text
http://localhost:3000
```

## Observacoes Tecnicas

- A `sessionId` fica no `sessionStorage` com a chave `chatbot.sessionId`.
- O frontend depende do backend `chatbot` estar rodando.
- O frontend depende da API de IA indiretamente, por meio do backend `chatbot`.
- A interface foi montada para demonstracao institucional e uso academico.

