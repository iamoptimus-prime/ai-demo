package com.app.demo.services.impl;

import com.app.demo.dto.ChatAPIResponse;
import com.app.demo.services.ChatService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class ChatServiceImpl implements ChatService {
    private final ChatClient chatClient;

    public ChatServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String chat(String query) {
        return chatClient.prompt()
                .user(query)
                .call()
                .content();
    }
}
