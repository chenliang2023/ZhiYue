package com.example.demo.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterContentVO {
    private String chapterId;
    private String chapterTitle;
    private String contentText;
    private String contentHtml;
    private Integer wordCount;
    private Integer chapterOrder;
}