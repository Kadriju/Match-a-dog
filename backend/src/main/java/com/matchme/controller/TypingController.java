package com.matchme.controller;

import com.matchme.dto.TypingRequest;
import com.matchme.service.ChatService;
import java.security.Principal;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
public class TypingController {

    private final ChatService chatService;

    public TypingController(ChatService chatService) {
        this.chatService = chatService;
    }

    // The browser sends {"userId": 5} to /app/typing: "I am typing to user 5".
    @MessageMapping("/typing")
    public void typing(TypingRequest request, Principal principal) {
        if (request == null || request.userId() == null || principal == null) {
            return;
        }
        chatService.typing(Long.valueOf(principal.getName()), request.userId());
    }
}