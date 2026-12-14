package com.example.metadata_demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.metadata.EmptyRateLimit;
import org.springframework.ai.chat.metadata.PromptMetadata;
import org.springframework.ai.chat.metadata.RateLimit;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIController {
    private final ChatClient chatClient;
    private final DeepSeekChatModel chatModel;

    @GetMapping("/overview")
    public Map<String, Object> overview() {
        ChatResponse response = this.chatClient.prompt("你好").call().chatResponse();
        var metadata = response.getMetadata();
        return Map.of(
                "id", metadata.getId(),
                "model", metadata.getModel(),
                "usage", metadata.getUsage(),
                "rateLimit", metadata.getRateLimit(),
                "promptMetadata", metadata.getPromptMetadata()
        );
    }

    @GetMapping("/inspect")
    public List<Map<String, Object>> inspect(@RequestParam(defaultValue = "你好") String question) {
        ChatResponse response = this.chatClient.prompt(question)
                .advisors(new SimpleLoggerAdvisor())
                .call().chatResponse();

        PromptMetadata promptMetadata = response.getMetadata().getPromptMetadata();

        List<Map<String, Object>> out = new ArrayList<>();

        for (PromptMetadata.PromptFilterMetadata item : promptMetadata) {
            out.add(
                    Map.of("promptIndex", item.getPromptIndex(),
                            "filterMetadata", String.valueOf(item.getContentFilterMetadata()))
            );
        }
        return out;
    }

    @GetMapping("/check")
    public Map<String, Object> check(@RequestParam(defaultValue = "你好") String question) {
        ChatResponse response = this.chatClient.prompt(question).call().chatResponse();

        RateLimit rateLimit = response.getMetadata().getRateLimit();
        Map<String, Object> result = new LinkedHashMap<>();

        if (rateLimit instanceof EmptyRateLimit) {
            result.put("available", false);
            result.put("message", "该供应商没有返回限流信息");
            return result;
        }

        result.put("available", true);
        result.put("requestsLimit", rateLimit.getRequestsLimit());
        result.put("requestsRemaining", rateLimit.getRequestsRemaining());
        result.put("tokensLimit", rateLimit.getTokensLimit());
        result.put("tokensRemaining", rateLimit.getTokensRemaining());

        Duration tokensReset = rateLimit.getTokensReset();
        result.put("tokensResetSeconds", tokensReset == null ? null : tokensReset.toSeconds());

        return result;
    }

    @GetMapping("/usage")
    public Map<String, Object> usage() {
        ChatResponse response = this.chatClient.prompt("你好").call().chatResponse();

        Usage usage = response.getMetadata().getUsage();

        Map<String, Object> result = new LinkedHashMap<>();

        if (usage == null) {
            result.put("available", false);
            return result;
        }

        result.put("available", true);
        result.put("promptTokens", usage.getPromptTokens());
        result.put("completionTokens", usage.getCompletionTokens());
        result.put("totalTokens", usage.getTotalTokens());
        result.put("nativeUsageType", usage.getNativeUsage() == null
                ? null
                : usage.getNativeUsage().getClass().getName());
        return result;
    }
}
