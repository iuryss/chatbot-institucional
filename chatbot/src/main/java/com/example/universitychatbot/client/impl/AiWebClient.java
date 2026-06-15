package com.example.universitychatbot.client.impl;

import com.example.universitychatbot.client.AiClient;
import com.example.universitychatbot.dto.external.ai.AiChatRequest;
import com.example.universitychatbot.dto.external.ai.AiChatResponse;
import com.example.universitychatbot.exception.ExternalServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class AiWebClient implements AiClient {

    private static final Logger log = LoggerFactory.getLogger(AiWebClient.class);

    private final WebClient webClient;

    public AiWebClient(@Qualifier("aiApiWebClient") WebClient webClient) {
        this.webClient = webClient;
    }

    @Override
    public Mono<AiChatResponse> ask(AiChatRequest request) {
        return webClient.post()
                .uri("/api/chat")
                .bodyValue(request)
                .retrieve()
                .onStatus(HttpStatusCode::isError, response -> response.bodyToMono(String.class)
                        .defaultIfEmpty("")
                        .flatMap(body -> {
                            log.error("event=ai_service_error status={} responseBody={}", response.statusCode(), body);
                            return Mono.error(new ExternalServiceException(
                                    response.statusCode().is4xxClientError()
                                            ? "AI service rejected the request payload"
                                            : "AI service is unavailable at the moment"));
                        }))
                .bodyToMono(AiChatResponse.class)
                .onErrorMap(exception ->
                        exception instanceof ExternalServiceException
                                ? exception
                                : new ExternalServiceException("Error while communicating with AI service", exception));
    }
}
