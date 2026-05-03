// src/main/java/com/example/demo/entity/Idea.java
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
@Table(name = "ideas")
public class Idea {
    @Id
    @Column(name = "idea_id", length = 36)
    private String ideaId;

    @Column(name = "book_id", length = 36, nullable = false)
    private String bookId;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "chapter_id", length = 36, nullable = false)
    private String chapterId;

    @Column(name = "selected_text", columnDefinition = "TEXT", nullable = false)
    private String selectedText;

    @Column(name = "idea_text", columnDefinition = "LONGTEXT")
    private String idea;

    @Column(name = "start_pos", nullable = false)
    private Integer startPos;

    @Column(name = "end_pos", nullable = false)
    private Integer endPos;

    @Enumerated(EnumType.STRING)
    @Column(name = "mark_style", length = 20, nullable = false)
    private MarkStyle markStyle = MarkStyle.UNDERLINE;

    @Enumerated(EnumType.STRING)
    @Column(name = "visibility", length = 20, nullable = false)
    private Visibility visibility = Visibility.PRIVATE;

    /**
     * 新增颜色字段（如 Hex 格式），可为空或有默认值
     */
    @Column(name = "color", length = 20)
    private String color = "#FFFF00";

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        if (this.ideaId == null) {
            this.ideaId = UUID.randomUUID().toString();
        }
        this.createTime = LocalDateTime.now();
        this.updateTime = this.createTime;
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }
}
