package com.example.chat_client_demo.configs;

import com.example.chat_client_demo.advisors.SimpleLoggerAdvisor;
import com.example.chat_client_demo.properties.ModelProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.model.chat.client.autoconfigure.ChatClientBuilderConfigurer;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ModelProperties.class)
@RequiredArgsConstructor
public class ChatClientConfig {

    private final ModelProperties modelProperties;

    @Bean("deepseek")
    public ChatClient deepseek() {
        return this.buildChatClient("deepseek");
    }

    @Bean("qwen")
    public ChatClient qwen() {
        return this.buildChatClient("qwen");
    }

    private ChatClient buildChatClient(String name) {
        var spec = modelProperties.models().get(name);
        var chatModel = OpenAiChatModel.builder()
                .options(OpenAiChatOptions.builder()
                        .baseUrl(spec.baseUrl())
                        .apiKey(spec.apiKey())
                        .model(spec.model())
                        .temperature(spec.temperature())
                        .build())
                .build();

        ChatClient.Builder builder = ChatClient.builder(chatModel);
        builder.defaultAdvisors(new org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor());
        return builder.build();
    }
}
