package com.toymall.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek 大模型客户端（OpenAI 兼容的 chat/completions 协议）
 * <p>
 * 配置项（application.yml，也可用环境变量 DEEPSEEK_API_KEY 覆盖）：
 * <pre>
 * toymall:
 *   ai:
 *     deepseek:
 *       enabled: true
 *       base-url: https://api.deepseek.com
 *       api-key: sk-xxxxxxxx
 *       model: deepseek-chat
 *       timeout: 30000
 * </pre>
 * 调用失败（无 key、超时、网络异常）时返回 null，由上层自动降级为本地能力。
 */
@Component
@Slf4j
public class DeepSeekClient {

    @Value("${toymall.ai.deepseek.enabled:true}")
    private boolean enabled;

    @Value("${toymall.ai.deepseek.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Value("${toymall.ai.deepseek.api-key:}")
    private String apiKey;

    @Value("${toymall.ai.deepseek.model:deepseek-chat}")
    private String model;

    @Value("${toymall.ai.deepseek.timeout:30000}")
    private int timeout;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 是否已配置可用（enabled + api-key 非空） */
    public boolean isConfigured() {
        String key = resolveApiKey();
        return enabled && StringUtils.hasText(key);
    }

    public String getModel() {
        return model;
    }

    /** 优先使用配置里的 key，其次读取环境变量 DEEPSEEK_API_KEY */
    private String resolveApiKey() {
        if (StringUtils.hasText(apiKey)) return apiKey.trim();
        String env = System.getenv("DEEPSEEK_API_KEY");
        return StringUtils.hasText(env) ? env.trim() : "";
    }

    /**
     * 聊天补全（非流式）
     *
     * @param messages 消息列表，每条含 role(user/assistant/system) 与 content
     * @return 模型回复文本；失败返回 null
     */
    public String chat(List<Map<String, String>> messages, double temperature, int maxTokens) {
        if (!isConfigured()) {
            log.debug("DeepSeek 未配置 api-key，跳过调用");
            return null;
        }
        try {
            SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
            factory.setConnectTimeout(Math.min(timeout, 10000));
            factory.setReadTimeout(timeout);
            RestTemplate restTemplate = new RestTemplate(factory);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(resolveApiKey());

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", messages);
            body.put("temperature", temperature);
            body.put("max_tokens", maxTokens);
            body.put("stream", false);

            String url = baseUrl.endsWith("/")
                    ? baseUrl + "chat/completions"
                    : baseUrl + "/chat/completions";
            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);
            String response = restTemplate.postForObject(url, entity, String.class);
            if (!StringUtils.hasText(response)) return null;

            JsonNode root = objectMapper.readTree(response);
            JsonNode content = root.path("choices").path(0).path("message").path("content");
            if (content.isTextual()) {
                return content.asText().trim();
            }
            log.warn("DeepSeek 返回格式异常: {}", response.length() > 300 ? response.substring(0, 300) : response);
            return null;
        } catch (Exception e) {
            log.warn("DeepSeek 调用失败，已降级为本地能力: {}", e.getMessage());
            return null;
        }
    }

    /** 便捷方法：单轮对话 */
    public String chat(String systemPrompt, String userPrompt, double temperature, int maxTokens) {
        List<Map<String, String>> messages = new ArrayList<>();
        if (StringUtils.hasText(systemPrompt)) {
            messages.add(Map.of("role", "system", "content", systemPrompt));
        }
        messages.add(Map.of("role", "user", "content", userPrompt));
        return chat(messages, temperature, maxTokens);
    }
}
