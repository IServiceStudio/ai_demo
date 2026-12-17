package com.example.struct_demo.controller;

import com.example.struct_demo.converters.YamlMapConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ResponseEntity;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.converter.*;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ai")
public class AIController {
    private final ChatClient chatClient;
    private final YamlMapConverter yamlMapConverter;

    private record Person(String name, int age, List<String> hobbies) {
    }

    @GetMapping
    public Person basic(@RequestParam(defaultValue = "随便造一个人，带名字年龄和两个爱好") String question) {
        return this.chatClient.prompt().user(question).call().entity(Person.class);
    }

    @GetMapping("/list")
    public List<Person> list(@RequestParam(defaultValue = "生成三个虚构人物，每人有名字和年龄") String question) {
        return this.chatClient.prompt().user(question).call().entity(new ParameterizedTypeReference<List<Person>>() {
        });
    }

    @GetMapping("/entityParamSpec")
    public Person entityParamSpec(@RequestParam(defaultValue = "随便造一个人，带名字年龄和两个爱好") String question) {
        return this.chatClient.prompt().user(question).call().entity(Person.class, consumer -> {
            consumer.validateSchema();
            consumer.useProviderStructuredOutput();
        });
    }

    @GetMapping("/validate")
    public Person validate(@RequestParam(defaultValue = "随便造一个人，带名字年龄和两个爱好") String question) {
        var advisor = org.springframework.ai.chat.client.advisor
                .StructuredOutputValidationAdvisor.builder()
                .outputType(Person.class)
                .maxRepeatAttempts(3)
                .build();
        return this.chatClient.prompt().user(question).advisors(advisor).call().entity(Person.class);
    }

    @GetMapping("/responseEntity")
    public Map<String, Object> responseEntity() {
        // 注意：这是 org.springframework.ai.chat.client.ResponseEntity，不是 Spring MVC 的那个
        ResponseEntity<ChatResponse, Person> result = this.chatClient.prompt()
                .user("随便造一个人，必须有名字、年龄和两个爱好")
                .call()
                .responseEntity(Person.class);

        Person person = result.entity();
        ChatResponse raw = result.response();

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("person", person);
        out.put("model", raw.getMetadata().getModel());
        out.put("promptTokens", raw.getMetadata().getUsage().getPromptTokens());
        out.put("completionTokens", raw.getMetadata().getUsage().getCompletionTokens());
        out.put("totalTokens", raw.getMetadata().getUsage().getTotalTokens());
        return out;
    }

    @GetMapping("/yaml")
    public Map<String, String> yaml(@RequestParam(defaultValue = "随便造一个人，带名字年龄和两个爱好") String question) {
        return this.chatClient.prompt()
                .user("给我一个虚构人物的名字和年龄，用 YAML 平铺 key: value 输出")
                .call()
                .entity(this.yamlMapConverter);
    }

    @GetMapping("/map")
    public Map<String, Object> map() {
        return chatClient.prompt()
                .user("给我一个虚构人物的信息，字段你决定，至少包含名字")
                .call()
                .entity(new MapOutputConverter());
    }

    /** 要一串纯字符串（注意：它是逗号分隔，不是 JSON 数组） */
    @GetMapping("/default/list")
    public List<String> list() {
        return chatClient.prompt()
                .user("给我五个虚构人物的名字，用逗号隔开")
                .call()
                .entity(new ListOutputConverter());
    }

    @GetMapping("/clear")
    public Person clear() {
        var cleaner = CompositeResponseTextCleaner.builder()
                .addCleaner(new WhitespaceCleaner())
                .addCleaner(new MarkdownCodeBlockCleaner())
                .addCleaner(new WhitespaceCleaner())
                .build();

        // 注意 JsonMapper 是 Jackson 3 的 tools.jackson 包
        var converter = new BeanOutputConverter<>(Person.class, JsonMapper.builder().build(), cleaner);

        return chatClient.prompt().user("...").call().entity(converter);
    }
}
