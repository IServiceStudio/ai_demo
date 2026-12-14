package com.example.chat_client_demo.tools;

import org.springframework.ai.tool.annotation.Tool;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeTool {
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Tool(description = "获取当前时间")
    public String getCurrentTime() {
        return LocalDateTime.now().format(dateTimeFormatter);
    }
}
