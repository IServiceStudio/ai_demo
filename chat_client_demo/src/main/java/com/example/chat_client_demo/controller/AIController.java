package com.example.chat_client_demo.controller;

import com.example.chat_client_demo.advisors.MetadataAdvisor;
import com.example.chat_client_demo.tools.DateTimeTool;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/ai")
public class AIController {
    private final ChatClient deepSeek;
    private final ChatClient qwen;

    private record UserInfo(String name, String sex, String age, String phone, String email, String address) {
    }

    public AIController(
            @Qualifier("deepseek") ChatClient deepSeek,
            @Qualifier("qwen") ChatClient qwen
    ) {
        this.deepSeek = deepSeek;
        this.qwen = qwen;
    }

    @GetMapping("/deepseek")
    public String deepseek() {
        return this.deepSeek.prompt().user("你是谁").call().content();
    }

    @GetMapping("/qwen")
    public String qwen() {
        return this.qwen.prompt().user("你是谁").call().content();
    }

    @GetMapping("/userInfo")
    public UserInfo getUserInfo() {
        return this.qwen.prompt().user("你是谁").call().entity(UserInfo.class);
    }

    @GetMapping("/userInfos")
    public List<UserInfo> getUserInfos() {
        return this.qwen.prompt().user("随机10个生成中国人的虚假信息").call().entity(new ParameterizedTypeReference<List<UserInfo>>() {
        });
    }

    @GetMapping("/promptTemplate")
    public String promptTemplate(String style) {
        return this.qwen
                .prompt()
                .user(u -> u.text("讲一个{style}风格的笑话").param("style", style))
                .call()
                .content();
    }

    @GetMapping("/metadata")
    public String metadata() {
        return this.qwen
                .prompt()
                .user(u -> u.text("你好").metadata("time", "2020-02-02"))
                .advisors(new MetadataAdvisor())
                .call()
                .content();
    }

    @GetMapping("/logAdvisor")
    public String logAdvisor() {
        return this.qwen
                .prompt()
                .user("你好")
                .call()
                .content();
    }

    @GetMapping("/tool")
    public String tool() {
        return this.qwen
                .prompt()
                .tools(new DateTimeTool())
                .user("当前时间")
                .call()
                .content();
    }
}
