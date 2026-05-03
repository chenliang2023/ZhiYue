// src/main/java/com/example/demo/vo/IdeaVO.java
package com.example.demo.vo;

import com.example.demo.entity.MarkStyle;
import com.example.demo.entity.Visibility;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdeaVO {
    private String ideaId;
    // 作者信息
    private String userId;
    private String userName;
    private String avatarUrl;

    private String bookId;
    private String chapterId;
    private String selectedText;
    private String idea;
    private Integer startPos;
    private Integer endPos;
    private MarkStyle markStyle;
    private Visibility visibility;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    /**
     * 返回给前端的 color 字段
     */
    private String color;
}
