package com.example.universitychatbot.service;

import com.example.universitychatbot.dto.chat.ChatRequest;
import com.example.universitychatbot.dto.chat.ChatResponse;
import reactor.core.publisher.Mono;

public interface ChatService {

    Mono<ChatResponse> sendMessage(ChatRequest request);
}
