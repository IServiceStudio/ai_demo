package com.example.advisor_demo.tools;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.time.LocalDate;
import java.util.Map;

@Slf4j
public class WeatherTool {
    private static final Map<String, Integer> TEMPERATURES = Map.of(
            "北京", 3,
            "石家庄", 5,
            "上海", 8);

    @Tool(description = "查询指定城市明日的天气温度（摄氏度）")
    public String tomorrowWeather(@ToolParam(description = "城市名，例如：北京") String city) {
        Integer temp = TEMPERATURES.get(city);
        if (temp == null) {
            return "未收录「" + city + "」的天气数据";
        }
        log.debug(city);
        return city + " " + LocalDate.now().plusDays(1) + " 晴，气温 " + temp + " 度";
    }
}
