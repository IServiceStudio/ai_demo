package com.example.prompt_demo.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.chat.prompt.SystemPromptTemplate;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
public class AIController {
    private final ChatClient chatClient;

    @GetMapping("/prompt")
    public Map<String, Object> prompt(@RequestParam(defaultValue = "你好") String message) {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("你是一个说话简介的助手"),
                new UserMessage("第一句话"),
                new UserMessage(message)
        ));

        return Map.of(
                "systemMessage", prompt.getSystemMessage().getText(),
                "systemMessages", prompt.getSystemMessages().stream().map(m -> m.getText()).toList(),
                "userMessage", prompt.getUserMessage().getText(),
                "userMessages", prompt.getUserMessages().stream().map(m -> m.getText()).toList(),
                "lastUserOrTool", prompt.getLastUserOrToolResponseMessage().getText()
        );
    }

    @GetMapping("/history")
    public String history() {
        Prompt prompt = new Prompt(List.of(
                new SystemMessage("你只回答一个词，不要解释"),
                new UserMessage("中国的首都是哪里"),
                new AssistantMessage("北京"),
                new UserMessage("它有多少人口")
        ));
        return this.chatClient.prompt(prompt).call().content();
    }

    @GetMapping("/asString")
    public String asString() {
        PromptTemplate template = PromptTemplate.builder()
                .template("用一句话解释{topic}")
                .build();

        return template.render(Map.of("topic", "hello world"));
    }

    @GetMapping("/asMessage")
    public String asMessage() {
        PromptTemplate template = PromptTemplate.builder()
                .template("用一句话解释{topic}")
                .build();

        Message message = template.createMessage(Map.of("topic", "hello world"));
        return message.getMessageType() + "->" + message.getText();
    }

    @GetMapping("/asPrompt")
    public String asPrompt() {
        PromptTemplate template = PromptTemplate.builder()
                .template("用一句话解释{topic}")
                .build();

        Prompt prompt = template.create(Map.of("topic", "hello world"));
        return this.chatClient.prompt(prompt).call().content();
    }

    @GetMapping("/delimiter")
    public String delimiter() {
        PromptTemplate template = PromptTemplate.builder()
                .renderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .template("""
                        根据下面的 JSON，用一句话介绍这个人。
                        JSON: {"name": "<name>", "job": "<job>"}
                        注意只输出那句介绍，不要输出 JSON。
                        """)
                .build();
        Prompt prompt = template.create(Map.of("name", "张三", "job", "程序员"));
        return this.chatClient.prompt(prompt).call().content();
    }

    @Value("classpath:/prompts/system-message.st")
    private Resource systemResource;

    @GetMapping("/resource")
    public String chat(@RequestParam(defaultValue = "介绍一下你自己") String question) {
        SystemPromptTemplate template = new SystemPromptTemplate(systemResource);
        Message systemMessage = template.createMessage(Map.of(
                "name", "小豆",
                "voice", "专业但友好"
        ));
        Prompt prompt = new Prompt(List.of(systemMessage, new UserMessage(question)));
        return this.chatClient.prompt(prompt).call().content();
    }

    @GetMapping("/effective")
    public Map<String, Object> effective(@RequestParam(defaultValue = "我上周买的鞋能退吗") String question) {
        String template = """
                【指令】你是电商售后客服，只处理退换货问题，其他问题一律回复"请咨询其他客服"。
                【背景】现行政策：签收 7 天内无理由退货；15 天内质量问题可换货；超过 15 天不予受理。
                【用户问题】<question>
                【输出要求】只输出 JSON，不要任何解释文字：
                {"answer": "给用户看的一句话", "canReturn": true 或 false}
                """;
        PromptTemplate promptTemplate = PromptTemplate.builder()
                .renderer(StTemplateRenderer.builder()
                        .startDelimiterToken('<')
                        .endDelimiterToken('>')
                        .build())
                .template(template)
                .build();

        Prompt prompt = promptTemplate.create(Map.of("question", question));

        ChatResponse chatResponse = this.chatClient.prompt(prompt).call().chatResponse();

        Usage usage = chatResponse.getMetadata().getUsage();

        return Map.of(
                "answer", chatResponse.getResult().getOutput().getText(),
                "promptTokens", usage == null ? -1 : usage.getPromptTokens(),
                "completionTokens", usage == null ? -1 : usage.getCompletionTokens(),
                "totalTokens", usage == null ? -1 : usage.getTotalTokens()
        );
    }
}
