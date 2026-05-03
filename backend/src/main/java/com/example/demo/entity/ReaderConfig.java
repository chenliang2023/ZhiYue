package com.example.demo.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "reader_config")
public class ReaderConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "font_size")
    private Integer fontSize = 16;

    @Column(name = "line_height")
    private Double lineHeight = 1.8;

    @Column(name = "theme", length = 20)
    private String theme = "LIGHT";

    @Column(name = "page_width", length = 20)
    private String pageWidth = "NORMAL";

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 更新时间自动设置
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}