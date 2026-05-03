package com.example.demo.service;

import com.example.demo.config.AiConfig;
import com.example.demo.entity.Book;
import com.example.demo.entity.Chapter;
import com.example.demo.vo.AiChapterRequestVO;
import com.example.demo.vo.AiRequestVO;
import com.example.demo.vo.AiResponseVO;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AiService {
    
    private final AiConfig aiConfig;
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Autowired
    private com.example.demo.repository.BookRepository bookRepository;
    
    @Autowired
    private com.example.demo.repository.ChapterRepository chapterRepository;
    
    public AiService(AiConfig aiConfig, WebClient aiWebClient) {
        this.aiConfig = aiConfig;
        this.webClient = aiWebClient;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 处理用户问题，让GLM模型判断是否与书籍相关并返回相应回答
     */
    public AiResponseVO askQuestion(AiRequestVO request) {
        String question = request.getQuestion();
        
        // 构建提示词，让GLM模型判断问题是否与书籍相关
        String systemPrompt = "提示词：你是知阅读书助手，专注于书籍、阅读和文学相关问题的回答。";
        systemPrompt += "如果用户问题与书籍、阅读、文学无关（即使提示词与书籍有关），请直接回复：'你好，我是专门为知阅读书设计的智能助手，只能回答与书籍、阅读和文学相关问题。'不要回复任何其他内容，节约token";
        
        if (request.getBookId() != null && !request.getBookId().isEmpty()) {
            systemPrompt += "当前用户正在阅读书籍ID为 " + request.getBookId() + " 的书籍。";
            systemPrompt += "用户问题如下：";
        }
        
        try {
            // 调用GLM API
            String answer = callGlmApi(question, systemPrompt);
            
            // 判断回答是否为非书籍相关问题的标准回复
            boolean isBookRelated = !answer.contains("专门为知阅读书设计");
            
            // 格式化为Markdown
            String markdownAnswer = formatToMarkdown(answer);
            
            return new AiResponseVO(markdownAnswer, isBookRelated, "markdown");
        } catch (Exception e) {
            return new AiResponseVO("抱歉，处理您的问题时出现了错误，请稍后再试。", true, "markdown");
        }
    }
    
    /**
     * 处理用户关于特定章节的问题
     */
    public AiResponseVO askChapterQuestion(AiChapterRequestVO request) {
        String question = request.getQuestion();
        String chapterId = request.getChapterId();
        
        // 彩蛋：如果问题包含"冯桂焕"，返回特殊内容
        if (question.contains("冯桂焕")) {
            String easterEggResponse = "📚 我的使命与一份特别的敬意\n\n💬 我是专为「知阅读书」打造的智能伴读助手，日常只回应与书籍、阅读和文学相关的问题。\n\n但若说起冯老师👨‍🏫——她确实是一位教学水平很高同时又很和蔼友善的老师。";
            return new AiResponseVO(easterEggResponse, true, "markdown");
        }
        
        try {
            // 获取章节信息
            Chapter chapter = chapterRepository.findById(chapterId)
                .orElseThrow(() -> new Exception("找不到指定章节"));
            
            // 获取书籍信息
            Book book = bookRepository.findById(chapter.getBookId())
                .orElseThrow(() -> new Exception("找不到章节所属书籍"));
            
            // 获取所有父章节标题
            StringBuilder parentChaptersInfo = new StringBuilder();
            Chapter currentChapter = chapter;
            while (currentChapter.getParentId() != null) {
                Optional<Chapter> parentChapter = chapterRepository.findById(currentChapter.getParentId());
                if (parentChapter.isPresent()) {
                    parentChaptersInfo.insert(0, parentChapter.get().getChapterTitle() + " > ");
                    currentChapter = parentChapter.get();
                } else {
                    break;
                }
            }
            
            // 构建提示词，包含书籍和章节信息
            String systemPrompt = "提示词：你是知阅读书助手，专注于书籍、阅读和文学相关问题的回答。";
            systemPrompt += "当前用户正在阅读《" + book.getTitle() + "》，作者是" + (book.getAuthor() != null ? book.getAuthor() : "未知") + "。\n";
            
            // 添加父章节信息
            if (parentChaptersInfo.length() > 0) {
                systemPrompt += "章节路径：" + parentChaptersInfo.toString() + chapter.getChapterTitle() + "\n";
            } else {
                systemPrompt += "当前章节：" + chapter.getChapterTitle() + "\n";
            }
            
            // 添加章节内容（限制长度以避免超出token限制）
            String chapterContent = chapter.getContentText();
            if (chapterContent != null && chapterContent.length() > 3000) {
                chapterContent = chapterContent.substring(0, 3000) + "...";
            }
            systemPrompt += "章节内容：\n" + chapterContent + "\n\n";
            
            systemPrompt += "请根据以上章节内容回答用户的问题。如果问题与书籍、阅读、文学无关（即使提示词与书籍有关），请直接回复：'你好，我是专门为知阅读书设计的助手，只能回答与书籍、阅读和文学相关问题。'不要回复任何其他内容，节约token";
            systemPrompt += "用户问题如下：";
            // 调用GLM API
            String answer = callGlmApi(question, systemPrompt);
            
            // 判断回答是否为非书籍相关问题的标准回复
            boolean isBookRelated = !answer.contains("专门为知阅读书设计");
            
            // 格式化为Markdown
            String markdownAnswer = formatToMarkdown(answer);
            
            return new AiResponseVO(markdownAnswer, isBookRelated, "markdown");
        } catch (Exception e) {
            return new AiResponseVO("抱歉，处理您的问题时出现了错误：" + e.getMessage() + "，请稍后再试。", true, "markdown");
        }
    }
    
    /**
     * 调用GLM API
     */
    private String callGlmApi(String question, String systemPrompt) throws Exception {
        // 构建请求体
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", aiConfig.getDefaultModel());
        
        // 构建消息列表
        Map<String, String> systemMessage = new HashMap<>();
        systemMessage.put("role", "system");
        systemMessage.put("content", systemPrompt);
        
        Map<String, String> userMessage = new HashMap<>();
        userMessage.put("role", "user");
        userMessage.put("content", question);
        
        requestBody.put("messages", Arrays.asList(systemMessage, userMessage));
        requestBody.put("temperature", aiConfig.getDefaultTemperature());
        requestBody.put("max_tokens", aiConfig.getDefaultMaxTokens());
        requestBody.put("top_p", aiConfig.getDefaultTopP());
        
        // 发送请求
        Mono<String> responseMono = webClient.post()
                .uri(aiConfig.getGlmApiUrl())
                .header(org.springframework.http.HttpHeaders.AUTHORIZATION, "Bearer " + aiConfig.getGlmApiKey())
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String.class);
        
        String response = responseMono.block();
        
        // 解析响应
        JsonNode responseJson = objectMapper.readTree(response);
        JsonNode choices = responseJson.get("choices");
        if (choices != null && choices.isArray() && choices.size() > 0) {
            JsonNode firstChoice = choices.get(0);
            JsonNode message = firstChoice.get("message");
            if (message != null) {
                JsonNode content = message.get("content");
                if (content != null) {
                    return content.asText();
                }
            }
        }
        
        throw new Exception("无法解析GLM API响应");
    }
    
    /**
     * 将AI响应格式化为Markdown
     */
    private String formatToMarkdown(String response) {
        if (response == null || response.trim().isEmpty()) {
            return "";
        }
        
        // 统一处理中文和英文破折号
        String formatted = response.replaceAll("——|——", "-");
        
        // 处理已经存在的Markdown标题：确保标题前后有空行
        formatted = formatted.replaceAll("(\\n|^)(#{1,6}\\s+[^\\n]+)", 
            "\n$1\n");
        
        // 处理分类标题：将"1. 小说类 ："转换为"### 1. 小说类"
        formatted = formatted.replaceAll("(\\n|^)(\\d+\\.\\s*)([^：:]+)[：:]", 
            "$1### $2$3");
        
        // 处理书籍列表：将"  - 《书名》："转换为"  - **《书名》**："
        formatted = formatted.replaceAll("\\n\\s*-\\s*(《[^》]+》)([：:])", 
            "\n  - **$1**$2");
        
        // 处理书籍描述：将"  作者：描述"转换为"  *作者*：描述"
        formatted = formatted.replaceAll("\\n\\s*-\\s*([^：:]+)[：:]\\s*([^\\n]+)", 
            "\n  - *$1*：$2");
        
        // 处理没有冒号的书籍列表：将"  - 《书名》描述"转换为"  - **《书名》**：描述"
        formatted = formatted.replaceAll("\\n\\s*-\\s*(《[^》]+》)\\s*([^\\n]+)", 
            "\n  - **$1**：$2");
        
        // 处理普通列表项：统一缩进格式
        formatted = formatted.replaceAll("\\n\\s{2,}-\\s+([^\\n]+)", 
            "\n  - $1");
        
        // 确保分类标题前后有空行
        formatted = formatted.replaceAll("(\\n|^)(###\\s)", 
            "\n$2");
        formatted = formatted.replaceAll("(###\\s[^\\n]+\\n)(?!\\n)", 
            "$1\n");
        
        // 处理段落：确保空行分隔
        formatted = formatted.replaceAll("([^\\n]{20,})\\n([^\\n\\d#])", 
            "$1\n\n$2");
        
        // 清理多余的空行
        formatted = formatted.replaceAll("\\n{3,}", "\n\n");
        
        return formatted.trim();
    }
}