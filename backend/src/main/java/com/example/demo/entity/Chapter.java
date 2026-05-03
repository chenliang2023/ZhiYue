package com.example.demo.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "chapters")
public class Chapter {
    @Id
    @Column(name = "chapter_id", length = 36)
    private String chapterId;

    @Column(name = "book_id", length = 36, nullable = false)
    private String bookId;

    @Column(name = "chapter_title", nullable = false, length = 255)
    private String chapterTitle;

    @Column(name = "chapter_order", nullable = false)
    private Integer chapterOrder;

    @Column(name = "level", nullable = false)
    private Integer level = 1;

    @Column(name = "parent_id", length = 36)
    private String parentId;

    @Column(name = "is_leaf", nullable = false)
    private Boolean isLeaf = true;

    @Column(name = "source_file", length = 255)
    private String sourceFile;

    @Column(name = "fragment_id", length = 100)
    private String fragmentId;

    @Column(name = "content_text", columnDefinition = "LONGTEXT")
    private String contentText;

    @Column(name = "content_html", columnDefinition = "LONGTEXT")
    private String contentHtml;

    @Column(name = "word_count")
    private Integer wordCount = 0;
    
    // 自定义构造函数，用于生成UUID
    public Chapter(String bookId, String chapterTitle, Integer chapterOrder, Integer level, String parentId, Boolean isLeaf) {
        this.chapterId = UUID.randomUUID().toString();
        this.bookId = bookId;
        this.chapterTitle = chapterTitle;
        this.chapterOrder = chapterOrder;
        this.level = level;
        this.parentId = parentId;
        this.isLeaf = isLeaf;
    }
    
    // 自定义setter，用于计算字数
    public void setContentText(String contentText) {
        this.contentText = contentText;
        // 计算字数
        if (contentText != null) {
            this.wordCount = contentText.length();
        }
    }
}