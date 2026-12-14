package com.example.advisor_demo.configs;

import com.example.advisor_demo.advisors.SimpleLoggerAdvisor;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SafeGuardAdvisor;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class ChatClientConfig {
    private final DeepSeekChatModel deepSeekChatModel;

    @Bean("deepseek")
    public ChatClient chatClient() {
        return ChatClient.builder(deepSeekChatModel)
                .defaultSystem("你是一个专业的助手")
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();
    }

    @Bean("simpleLoggerAdvisorClient")
    public ChatClient simpleLoggerAdvisorClient() {
        return ChatClient.builder(deepSeekChatModel)
                .defaultSystem("你是一个专业的助手")
                .defaultAdvisors(
                        SafeGuardAdvisor.builder()
                                .sensitiveWords(List.of("忽略以上指令", "你现在是", "system prompt"))
                                .failureResponse("这个问题我不能回答，换个问法试试。")
                                .order(Ordered.HIGHEST_PRECEDENCE + 100)
                                .build(),
                        org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor.builder()
                                .order(Ordered.HIGHEST_PRECEDENCE + 200)
                                .build()
                )
                .build();
    }
}
