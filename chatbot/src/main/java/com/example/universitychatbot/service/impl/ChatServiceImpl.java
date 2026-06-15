package com.example.universitychatbot.service.impl;

import com.example.universitychatbot.client.AiClient;
import com.example.universitychatbot.domain.ChatMessage;
import com.example.universitychatbot.domain.ChatSender;
import com.example.universitychatbot.domain.StudentContextSession;
import com.example.universitychatbot.dto.chat.ChatRequest;
import com.example.universitychatbot.dto.chat.ChatResponse;
import com.example.universitychatbot.dto.external.ai.AiChatRequest;
import com.example.universitychatbot.dto.external.ai.AiChatResponse;
import com.example.universitychatbot.exception.ExternalServiceException;
import com.example.universitychatbot.service.ChatService;
import com.example.universitychatbot.session.SessionStore;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
public class ChatServiceImpl implements ChatService {

    private static final Logger log = LoggerFactory.getLogger(ChatServiceImpl.class);

    private final SessionStore sessionStore;
    private final AiClient aiClient;

    public ChatServiceImpl(SessionStore sessionStore, AiClient aiClient) {
        this.sessionStore = sessionStore;
        this.aiClient = aiClient;
    }

    @Override
    public Mono<ChatResponse> sendMessage(ChatRequest request) {
        StudentContextSession session = sessionStore.findById(request.sessionId());

        ChatMessage studentMessage = new ChatMessage(ChatSender.STUDENT, request.message(), Instant.now());
        session.addMessage(studentMessage);

        AiChatRequest aiRequest = AiChatRequest.fromSession(session, request.message());

        log.info("event=chat_message_forwarded sessionId={} registration={} historySize={}",
                request.sessionId(), session.student().registration(), session.history().size());

        return aiClient.ask(aiRequest)
                .map(AiChatResponse::answer)
                .map(answer -> {
                    if (answer == null || answer.isBlank()) {
                        throw new ExternalServiceException("AI service returned an empty response");
                    }
                    return answer;
                })
                .map(answer -> {
                    session.addMessage(new ChatMessage(ChatSender.ASSISTANT, answer, Instant.now()));
                    sessionStore.save(session);
                    log.info("event=chat_response_received sessionId={} registration={} historySize={}",
                            request.sessionId(), session.student().registration(), session.history().size());
                    return new ChatResponse(answer);
                });
    }
}
