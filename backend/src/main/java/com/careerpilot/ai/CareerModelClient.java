package com.careerpilot.ai;

import com.careerpilot.common.ApiException;
import com.careerpilot.domain.Rules;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * 全项目只有这一处发起大模型调用。提示词由调用方组装，模型不能自由调工具。
 * 密钥由 Spring 配置读取，不进库、不进接口。
 */
@Component
public class CareerModelClient {

    private static final Logger log = LoggerFactory.getLogger(CareerModelClient.class);
    private final String apiKey;

    public CareerModelClient(@Value("${CAREERPILOT_API_KEY:}") String apiKey) {
        this.apiKey = apiKey;
    }

    public String complete(String apiUrl, String modelName, int timeoutSeconds, String prompt) {
        if (apiKey.isBlank()) {
            throw new ApiException("模型密钥未配置，本次没有生成回复。");
        }
        try {
            OpenAiChatModel model = OpenAiChatModel.builder()
                    .apiKey(apiKey)
                    .baseUrl(Rules.normalizeModelBase(apiUrl))
                    .modelName(modelName)
                    .timeout(Duration.ofSeconds(timeoutSeconds))
                    .maxRetries(0)
                    .logRequests(false)
                    .logResponses(false)
                    .build();
            String reply = model.generate(prompt);
            if (reply == null || reply.isBlank()) {
                throw new ApiException("模型暂时没有回应，本轮内容没有保存。");
            }
            return reply.trim();
        } catch (ApiException ex) {
            throw ex;
        } catch (RuntimeException ex) {
            log.warn("模型调用失败：{}", ex.toString());
            throw new ApiException("模型暂时没有回应，本轮内容没有保存。");
        }
    }
}
