package com.example.demo.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookSearchVO {
    private String bookId;
    private String title;
    private String author;       // 添加作者字段
    private Integer totalChapters;  // 添加总章节数字段
    private String coverUrl;     // 添加封面URL字段
}