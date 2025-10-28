package com.HackSih.HealthBot.controller;

import com.HackSih.HealthBot.service.ChatService;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/chat")
@CrossOrigin(origins = "*") // Allow all origins (for dev & deployment)
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/ask")
    public Map<String, String> askBot(@RequestBody Map<String, String> payload) {
        String sessionId = payload.get("sessionId");
        String message = payload.get("message");

        if (sessionId == null || sessionId.trim().isEmpty()) {
            sessionId = UUID.randomUUID().toString();
        }

        if (message == null || message.trim().isEmpty()) {
            return Map.of(
                "reply", "Please enter a message.",
                "sessionId", sessionId
            );
        }

        String reply = chatService.handleMessage(sessionId, message.trim());
        return Map.of(
            "reply", reply,
            "sessionId", sessionId
        );
    }

    @GetMapping("/health")
    public Map<String, String> healthCheck() {
        return Map.of("status", "OK", "message", "Health Bot API is running!");
    }
}
