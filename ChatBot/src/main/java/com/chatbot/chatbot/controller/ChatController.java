package com.chatbot.chatbot.controller;

import com.chatbot.chatbot.service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")

public class ChatController {

    @Autowired
    private ChatService chatService;

    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        String response = chatService.getResponse(userMessage);
        return Map.of("reply", response);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "Chatbot is running!");
    }
}