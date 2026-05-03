package com.example.demo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;

@Configuration
public class AiConfig {
    
    @Value("${glm.api.key:3b1db65a06434ca2af82b43fdd14d67a.DdbaBXGuvjVOlLb9}")
    private String glmApiKey;
    
    @Value("${glm.api.url:https://open.bigmodel.cn/api/paas/v4/chat/completions}")
    private String glmApiUrl;
    
    @Value("${glm.api.timeout:60}")
    private int apiTimeoutSeconds;
    
    @Value("${glm.api.model:glm-4-flash}")
    private String defaultModel;
    
    @Value("${glm.api.temperature:0.5}")
    private double defaultTemperature;
    
    @Value("${glm.api.max_tokens:5000}")
    private int defaultMaxTokens;
    
    @Value("${glm.api.top_p:1.0}")
    private double defaultTopP;
    
    @Bean
    public WebClient aiWebClient() {
        // 配置HttpClient，设置连接和响应超时
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(apiTimeoutSeconds));
        
        return WebClient.builder()
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();
    }
    
    public String getGlmApiKey() {
        return glmApiKey;
    }
    
    public String getGlmApiUrl() {
        return glmApiUrl;
    }
    
    public int getApiTimeoutSeconds() {
        return apiTimeoutSeconds;
    }
    
    public String getDefaultModel() {
        return defaultModel;
    }
    
    public double getDefaultTemperature() {
        return defaultTemperature;
    }
    
    public int getDefaultMaxTokens() {
        return defaultMaxTokens;
    }
    
    public double getDefaultTopP() {
        return defaultTopP;
    }
}