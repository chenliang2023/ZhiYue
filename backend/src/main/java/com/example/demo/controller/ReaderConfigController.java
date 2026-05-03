package com.example.demo.controller;

import com.example.demo.service.ReaderConfigService;
import com.example.demo.vo.ApiResponse;
import com.example.demo.vo.ReaderConfigVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user/reader")
public class ReaderConfigController {
    
    @Autowired
    private ReaderConfigService readerConfigService;
    
    /**
     * 获取阅读设置
     */
    @GetMapping("/config")
    public ApiResponse<ReaderConfigVO> getReaderConfig() {
        try {
            ReaderConfigVO config = readerConfigService.getReaderConfig();
            return ApiResponse.success(config);
        } catch (Exception e) {
            return ApiResponse.error("400", "获取阅读设置失败: " + e.getMessage());
        }
    }
    
    /**
     * 更新阅读设置
     */
    @PostMapping("/config")
    public ApiResponse<Map<String, String>> updateReaderConfig(@RequestBody ReaderConfigVO configVO) {
        try {
            readerConfigService.updateReaderConfig(configVO);
            Map<String, String> result = new HashMap<>();
            result.put("msg", "设置已更新");
            return ApiResponse.success(result);
        } catch (Exception e) {
            return ApiResponse.error("400", "更新阅读设置失败: " + e.getMessage());
        }
    }
}