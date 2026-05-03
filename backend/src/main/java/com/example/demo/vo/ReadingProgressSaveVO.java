package com.example.demo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 6.2 保存阅读进度 请求体
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReadingProgressSaveVO {
    /** 0\~1 的进度百分比，可选 */
    private Double readingProgressPercent;

    /** 当前阅读章节，可选 */
    private String lastChapterId;

    /** 当前章节页的第一个字在该章节中的位置，可选 */
    private Integer lastFirstWordPos;
}
