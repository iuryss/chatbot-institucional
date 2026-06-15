package com.example.universitychatbot.controller;

import com.example.universitychatbot.dto.chat.ChatRequest;
import com.example.universitychatbot.dto.chat.ChatResponse;
import com.example.universitychatbot.service.ChatService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/message")
    @ResponseStatus(HttpStatus.OK)
    public Mono<ChatResponse> sendMessage(@Valid @RequestBody ChatRequest request) {
        return chatService.sendMessage(request);
    }
}
