package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 对应 5.1 添加书签接口 请求体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookmarkAddVO {
    private String bookId;
    private String chapterId;
    private Integer firstWordPos;
    private String title; // 可选
    private String note;  // 可选
}
