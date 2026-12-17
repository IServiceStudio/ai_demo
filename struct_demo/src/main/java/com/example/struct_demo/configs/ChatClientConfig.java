package com.example.struct_demo.configs;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ChatClientConfig {
    private final DeepSeekChatModel deepSeekChatModel;

    @Bean
    public ChatClient chatClient() {
        return ChatClient.builder(this.deepSeekChatModel)
                .build();
    }
}

