package com.example.universitychatbot.client;

import com.example.universitychatbot.dto.external.ai.AiChatRequest;
import com.example.universitychatbot.dto.external.ai.AiChatResponse;
import reactor.core.publisher.Mono;

public interface AiClient {

    Mono<AiChatResponse> ask(AiChatRequest request);
}
