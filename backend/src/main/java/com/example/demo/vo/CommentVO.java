package com.example.demo.vo;

import com.example.demo.entity.Visibility;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommentVO {
    private String commentId;
    private String ideaId;
    private String userId;
    private String userName;
    private String avatarUrl;
    private String content;
    private Visibility visibility;
    private LocalDateTime createTime;
    private boolean canDelete;
}
