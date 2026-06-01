package com.example.mechimate.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIService {

    @Value("${ai.api-key}")
    private String apiKey;

    @Value("${ai.model-url}")
    private String modelUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public String generateAnswer(String question) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            Map<String, Object> message = new HashMap<>();
            message.put("role", "user");
            message.put("content", question);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "qwen-turbo");
            requestBody.put("messages", List.of(message));
            requestBody.put("max_tokens", 1024);
            requestBody.put("temperature", 0.7);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            log.info("调用AI接口: {}", modelUrl);
            log.info("请求参数: {}", requestBody);

            ResponseEntity<String> response = restTemplate.exchange(
                    modelUrl,
                    HttpMethod.POST,
                    request,
                    String.class
            );

            log.info("AI接口响应状态: {}", response.getStatusCode());
            log.info("AI接口响应内容: {}", response.getBody());

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode root = objectMapper.readTree(response.getBody());
                
                JsonNode choices = root.get("choices");
                if (choices != null && choices.isArray() && choices.size() > 0) {
                    JsonNode messageNode = choices.get(0).get("message");
                    if (messageNode != null) {
                        JsonNode content = messageNode.get("content");
                        if (content != null) {
                            String answer = content.asText().trim();
                            log.info("AI回答生成成功: {}", answer);
                            return answer;
                        }
                    }
                    
                    JsonNode text = choices.get(0).get("text");
                    if (text != null) {
                        String answer = text.asText().trim();
                        log.info("AI回答生成成功(备用解析): {}", answer);
                        return answer;
                    }
                }
                
                JsonNode text = root.get("text");
                if (text != null) {
                    String answer = text.asText().trim();
                    log.info("AI回答生成成功(备用解析2): {}", answer);
                    return answer;
                }
            }
            
            log.warn("AI接口返回格式异常，使用本地知识库回答");
            return generateLocalAnswer(question);
            
        } catch (Exception e) {
            log.error("调用AI接口失败: {}", e.getMessage(), e);
            return generateLocalAnswer(question);
        }
    }

    private String generateLocalAnswer(String question) {
        String lowerQuestion = question.toLowerCase();
        
        if (lowerQuestion.contains("报到") || lowerQuestion.contains("时间")) {
            return "2024年本科新生报到时间为9月8日-9月9日，研究生新生报到时间为9月10日-9月11日。请携带录取通知书、身份证等相关材料准时到校。";
        } else if (lowerQuestion.contains("宿舍") || lowerQuestion.contains("住宿")) {
            return "宿舍由学院根据专业、班级统一分配，4人/间，配有独立卫生间、空调、书桌等设施。";
        } else if (lowerQuestion.contains("专业") || lowerQuestion.contains("课程")) {
            return "机电工程学院本科专业包括：机械工程、机械电子工程、工业工程、测控技术与仪器。";
        } else if (lowerQuestion.contains("奖学金") || lowerQuestion.contains("助学金")) {
            return "学校设立多种奖学金：国家奖学金（8000元/年）、国家励志奖学金（5000元/年）、校级奖学金等。";
        } else if (lowerQuestion.contains("军训")) {
            return "军训通常在开学后进行，为期约2周。内容包括队列训练、军事理论学习、内务整理等。";
        } else {
            return "感谢你的提问！关于\"" + question + "\"，你可以通过迎新系统或联系学院教务办获取详细信息。";
        }
    }
}