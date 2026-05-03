// src/main/java/com/example/demo/vo/IdeaUpdateVO.java
package com.example.demo.vo;

import com.example.demo.entity.MarkStyle;
import com.example.demo.entity.Visibility;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class IdeaUpdateVO {
    private String idea;
    private MarkStyle markStyle;
    private Visibility visibility;
    /**
     * 可更新 color
     */
    private String color;
}
