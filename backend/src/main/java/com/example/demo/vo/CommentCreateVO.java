package com.example.demo.vo;

import com.example.demo.entity.Visibility;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentCreateVO {
    private String content;
    private Visibility visibility; // 可选，默认 PUBLIC
}
