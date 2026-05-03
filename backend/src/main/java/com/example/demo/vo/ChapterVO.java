package com.example.demo.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChapterVO {
    private String chapterId;
    private String chapterTitle;
    private Integer chapterOrder;
    private Integer level;
    private String parentId;
    private Boolean isLeaf;
    private String sourceFile;
    private Integer wordCount;
}