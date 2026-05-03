// src/main/java/com/example/demo/entity/IdeaComment.java
package com.example.demo.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "idea_comment")
public class IdeaComment {
    @Id
    @Column(name = "id", length = 36)
    private String id;

    @Column(name = "idea_id", length = 36, nullable = false)
    private String ideaId;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "content", columnDefinition = "TEXT", nullable = false)
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", length = 20, nullable = false)
    private com.example.demo.entity.Visibility visibility = com.example.demo.entity.Visibility.PUBLIC;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 可选的冗余字段，便于前端显示（可为空）
    @Column(name = "user_name", length = 100)
    private String userName;

    @Column(name = "avatar_url", length = 512)
    private String avatarUrl;

    @PrePersist
    public void prePersist() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
        this.updateTime = this.createTime;
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
