package com.flyfish.springailearning.controller;

import com.flyfish.springailearning.service.OrderTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController("/session")
public class ChatSessionController {

    private final ChatClient chatClient;
    private final OrderTools orderTools;

    public ChatSessionController(ChatClient.Builder builder, OrderTools orderTools, SessionService sessionService) {

        this.orderTools = orderTools;
        this.chatClient = builder
                .defaultTools(orderTools)
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())
                .build();
    }

    @GetMapping(value = "/memory", produces = "text/html;charset=UTF-8")
    public Flux<String> memory(@RequestParam String sessionId, @RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .advisors(SessionAdvisors.session(sessionId))
                .stream()
                .content();
    }
}
