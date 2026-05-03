package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiChapterRequestVO {
    private String question;
    private String chapterId;  // 必填，指定章节ID
}