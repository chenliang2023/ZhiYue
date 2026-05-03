package com.example.demo.service;

import com.example.demo.entity.ReaderConfig;
import com.example.demo.repository.ReaderConfigRepository;
import com.example.demo.vo.ReaderConfigVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class ReaderConfigService {
    
    @Autowired
    private ReaderConfigRepository readerConfigRepository;
    
    /**
     * 获取阅读设置
     */
    public ReaderConfigVO getReaderConfig() {
        Optional<ReaderConfig> configOpt = readerConfigRepository.findFirstByOrderByIdAsc();
        
        if (configOpt.isPresent()) {
            ReaderConfig config = configOpt.get();
            return convertToVO(config);
        } else {
            // 如果没有找到配置，返回默认配置
            return new ReaderConfigVO(16, 1.8, "LIGHT", "NORMAL");
        }
    }
    
    /**
     * 更新阅读设置
     */
    public void updateReaderConfig(ReaderConfigVO configVO) {
        Optional<ReaderConfig> configOpt = readerConfigRepository.findFirstByOrderByIdAsc();
        
        ReaderConfig config;
        if (configOpt.isPresent()) {
            config = configOpt.get();
        } else {
            // 如果没有找到配置，创建新配置
            config = new ReaderConfig();
            config.setCreatedAt(LocalDateTime.now());
        }
        
        // 更新配置（只更新非空字段）
        if (configVO.getFontSize() != null) {
            config.setFontSize(configVO.getFontSize());
        }
        if (configVO.getLineHeight() != null) {
            config.setLineHeight(configVO.getLineHeight());
        }
        if (configVO.getTheme() != null) {
            config.setTheme(configVO.getTheme());
        }
        if (configVO.getPageWidth() != null) {
            config.setPageWidth(configVO.getPageWidth());
        }
        
        config.setUpdatedAt(LocalDateTime.now());
        readerConfigRepository.save(config);
    }
    
    /**
     * 转换实体为VO
     */
    private ReaderConfigVO convertToVO(ReaderConfig config) {
        ReaderConfigVO vo = new ReaderConfigVO();
        vo.setFontSize(config.getFontSize());
        vo.setLineHeight(config.getLineHeight());
        vo.setTheme(config.getTheme());
        vo.setPageWidth(config.getPageWidth());
        return vo;
    }
}