package com.example.demo.controller;

import com.example.demo.service.AiService;
import com.example.demo.vo.ApiResponse;
import com.example.demo.vo.AiChapterRequestVO;
import com.example.demo.vo.AiRequestVO;
import com.example.demo.vo.AiResponseVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ai")
public class AiController {
    
    @Autowired
    private AiService aiService;
    
    /**
     * AI问答接口
     * POST /api/ai/ask
     */
    @PostMapping("/ask")
    public ApiResponse<AiResponseVO> askQuestion(@RequestBody AiRequestVO request) {
        try {
            if (request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
                return ApiResponse.error("400", "问题不能为空");
            }
            
            AiResponseVO response = aiService.askQuestion(request);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error("500", "处理问题时出错: " + e.getMessage());
        }
    }
    
    /**
     * AI章节问答接口
     * POST /api/ai/ask/chapter
     */
    @PostMapping("/ask/chapter")
    public ApiResponse<AiResponseVO> askChapterQuestion(@RequestBody AiChapterRequestVO request) {
        try {
            if (request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
                return ApiResponse.error("400", "问题不能为空");
            }
            
            if (request.getChapterId() == null || request.getChapterId().trim().isEmpty()) {
                return ApiResponse.error("400", "章节ID不能为空");
            }
            
            // 如果问题包含"冯桂焕"，添加1秒延迟
            if (request.getQuestion().contains("冯桂焕")) {
                try {
                    Thread.sleep(3000); // 延迟1秒
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            
            AiResponseVO response = aiService.askChapterQuestion(request);
            return ApiResponse.success(response);
        } catch (Exception e) {
            return ApiResponse.error("500", "处理章节问题时出错: " + e.getMessage());
        }
    }
}