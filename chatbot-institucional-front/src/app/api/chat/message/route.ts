import { NextResponse } from "next/server";

type ChatRequest = {
  sessionId?: string;
  message?: string;
};

type ControllerChatSuccessResponse = {
  response?: string;
};

type ChatSuccessResponse = {
  response: string;
};

type ChatErrorResponse = {
  message?: string;
  code?: string;
  status?: number;
};

function buildErrorResponse(message: string, status: number, code?: string) {
  const body: ChatErrorResponse = {
    message,
    status,
  };

  if (code) {
    body.code = code;
  }

  return NextResponse.json(body, { status });
}

export async function POST(request: Request) {
  let body: ChatRequest;

  try {
    body = (await request.json()) as ChatRequest;
  } catch {
    return buildErrorResponse("Dados da mensagem invalidos.", 400, "INVALID_REQUEST_BODY");
  }

  const sessionId = body.sessionId?.trim();
  const message = body.message?.trim();

  if (!sessionId) {
    return buildErrorResponse("Sessao nao informada.", 401, "MISSING_SESSION");
  }

  if (!message) {
    return buildErrorResponse("Digite uma mensagem para continuar.", 400, "MISSING_MESSAGE");
  }

  const apiBaseUrl = process.env.CHATBOT_API_BASE_URL?.replace(/\/+$/, "");

  if (!apiBaseUrl) {
    return buildErrorResponse("Servico de chat nao configurado.", 500, "API_BASE_URL_NOT_CONFIGURED");
  }

  try {
    const response = await fetch(`${apiBaseUrl}/chat/message`, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
      },
      body: JSON.stringify({
        sessionId,
        message,
      }),
    });

    const data = (await response.json().catch(() => ({}))) as ControllerChatSuccessResponse & ChatErrorResponse;

    if (!response.ok) {
      return buildErrorResponse(data.message || "Nao foi possivel processar a mensagem.", response.status, data.code);
    }

    if (!data.response) {
      return buildErrorResponse("Resposta do chat invalida.", 502, "INVALID_CHAT_RESPONSE");
    }

    const successBody: ChatSuccessResponse = {
      response: data.response,
    };

    return NextResponse.json(successBody);
  } catch {
    return buildErrorResponse("Nao foi possivel conectar ao servico de chat.", 503, "CHAT_SERVICE_UNAVAILABLE");
  }
}
