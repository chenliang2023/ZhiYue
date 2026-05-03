// src/main/java/com/example/demo/vo/IdeaCreateVO.java
package com.example.demo.vo;

import com.example.demo.entity.MarkStyle;
import com.example.demo.entity.Visibility;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdeaCreateVO {
    private String bookId;
    private String chapterId;
    private String selectedText;
    private String idea;
    private Integer startPos;
    private Integer endPos;
    private MarkStyle markStyle;
    private Visibility visibility;
    /**
     * 新增 color 字段（可传 Hex 颜色字符串）
     */
    private String color;
}
