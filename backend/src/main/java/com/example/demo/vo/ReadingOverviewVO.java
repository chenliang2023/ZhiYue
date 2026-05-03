package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 6.1 书籍阅读概览
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadingOverviewVO {
    private String bookId;
    private String title;
    private String author;
    private String coverUrl;
    private Integer totalChapters;

    /** 整本书阅读进度（0\~1，例如0.12） */
    private Double readingProgressPercent;

    /** 上次看到的章节 */
    private String lastChapterId;

    /** 上次看到章节页的第一个字在该章节中的位置 */
    private Integer lastFirstWordPos;

    private Long bookmarkCount;
    private Long ideaCount;

    /** 目录简要信息，可复用 ChapterVO，只保留需要字段 */
    private List<ChapterVO> catalog;
}
