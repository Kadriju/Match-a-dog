package com.matchme.controller;

import com.matchme.dto.MessageResponse;
import com.matchme.dto.SendMessageRequest;
import com.matchme.dto.MessagePageResponse;
import com.matchme.dto.ChatSummaryResponse;
import com.matchme.service.ChatService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chats/{userId}/messages")
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse send(@AuthenticationPrincipal Jwt jwt,
                                @PathVariable("userId") Long userId,
                                @Valid @RequestBody SendMessageRequest request) {
        return chatService.sendMessage(Long.valueOf(jwt.getSubject()), userId, request.text());
    }

    @GetMapping("/chats")
    public List<ChatSummaryResponse> chats(@AuthenticationPrincipal Jwt jwt) {
        return chatService.listChats(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/chats/{userId}/messages")
    public MessagePageResponse history(@AuthenticationPrincipal Jwt jwt,
                                       @PathVariable("userId") Long userId,
                                       @RequestParam(name = "before", required = false) Long before,
                                       @RequestParam(name = "size", required = false) Integer size) {
        return chatService.getHistory(Long.valueOf(jwt.getSubject()), userId, before, size);
    }

    @PostMapping("/chats/{userId}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markRead(@AuthenticationPrincipal Jwt jwt, @PathVariable("userId") Long userId) {
        chatService.markRead(Long.valueOf(jwt.getSubject()), userId);
    }
}