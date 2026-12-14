package com.app.demo.controllers;

import com.app.demo.services.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping
    public ResponseEntity<String> sendMessage(@RequestParam String message,
                                              @RequestHeader String conversationId) {
        return ResponseEntity.status(HttpStatus.OK).body(chatService.chat(message, conversationId));
    }
}
