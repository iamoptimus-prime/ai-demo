package com.app.demo.services;

import com.app.demo.dto.ChatAPIResponse;

public interface ChatService {
    String chat(String query, String conversationId);
}
