package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 对应 5.2 书签列表 每条记录
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkVO {
    private String bookmarkId;
    private String chapterId;
    private String chapterTitle;
    private Integer firstWordPos;
    private String title;
    private String note;
    private LocalDateTime addTime;
}
