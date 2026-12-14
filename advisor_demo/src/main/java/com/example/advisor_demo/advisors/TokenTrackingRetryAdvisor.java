package com.example.advisor_demo.advisors;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.UsageAccumulator;
import org.springframework.ai.chat.client.advisor.api.CallAdvisor;
import org.springframework.ai.chat.client.advisor.api.CallAdvisorChain;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;

@Slf4j
@RequiredArgsConstructor
public class TokenTrackingRetryAdvisor implements CallAdvisor {
    private final int minLength;
    private final int maxAttempts;

    @Override
    public ChatClientResponse adviseCall(ChatClientRequest chatClientRequest, CallAdvisorChain callAdvisorChain) {
        UsageAccumulator usage = new UsageAccumulator();
        ChatClientRequest current = chatClientRequest;
        ChatClientResponse response = null;
        for (int attempt = 1; attempt <= maxAttempts; attempt++) {
            response = callAdvisorChain.copy(this).nextCall(current);

            ChatResponse chatResponse = response.chatResponse();
            if (chatResponse == null) {
                break;
            }

            // ② 每轮折进来，顺手打日志看清楚
            usage.addRoundResponse(chatResponse);
            logRound(attempt, chatResponse);

            String text = chatResponse.getResult().getOutput().getText();
            if (text != null && text.length() >= minLength) {
                break;
            }
            if (attempt == maxAttempts) {
                break;
            }

            current = current.mutate()
                    .prompt(current.prompt().augmentUserMessage(
                            current.prompt().getUserMessage().getText()
                                    + "\n回答太短了，请至少说 " + minLength + " 个字。"))
                    .build();
        }

        if (response == null) {
            return null;
        }

        // ③ 把累计值盖到最终响应上
        ChatClientResponse finalResponse = usage.applyAccumulatedUsage(response);
        logTotal(finalResponse);
        return finalResponse;
    }

    private void logRound(int attempt, ChatResponse chatResponse) {
        Usage u = chatResponse.getMetadata().getUsage();
        if (u == null) {
            log.info("第 {} 轮：模型没返回 usage", attempt);
            return;
        }
        log.info("第 {} 轮：prompt={}, completion={}, total={}",
                attempt, u.getPromptTokens(), u.getCompletionTokens(), u.getTotalTokens());
    }

    private void logTotal(ChatClientResponse response) {
        ChatResponse cr = response.chatResponse();
        if (cr == null || cr.getMetadata().getUsage() == null) {
            return;
        }
        Usage u = cr.getMetadata().getUsage();
        log.info("累计：prompt={}, completion={}, total={}",
                u.getPromptTokens(), u.getCompletionTokens(), u.getTotalTokens());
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
