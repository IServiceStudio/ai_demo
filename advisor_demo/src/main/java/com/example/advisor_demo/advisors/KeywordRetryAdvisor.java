package com.example.advisor_demo.advisors;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;

@RequiredArgsConstructor
public class KeywordRetryAdvisor implements CallAdvisor {
    private static final Logger log = LoggerFactory.getLogger(KeywordRetryAdvisor.class);
    private final String keyword;
    private final int maxAttempts;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        ChatClientRequest request = chatClientRequest;
        ChatClientResponse response = null;

        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            response = callAdvisorChain.copy(this).nextCall(request);

            String text = response.chatResponse() == null ? null : response.chatResponse().getResult().getOutput().getText();

            if (text != null && text.contains(keyword)) {
                log.info("第 {} 次尝试命中关键词「{}」", attempt, keyword);
                return response;
            }

            log.info("第 {} 次尝试未命中「{}」，改写请求重试", attempt, keyword);

            if (attempt == maxAttempts) {
                break;
            }

            request = request.mutate()
                    .prompt(request.prompt().augmentSystemMessage(
                            request.prompt().getUserMessage().getText() + "\n\n注意：回答中必须出现「" + keyword + "」这个词。"
                    )).build();
        }
        return response;
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
