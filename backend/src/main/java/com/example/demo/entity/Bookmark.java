// src/main/java/com/example/demo/entity/Bookmark.java
package com.example.demo.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "bookmarks",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_bookmark_book_chapter_pos_user",
                        columnNames = {"book_id", "chapter_id", "first_word_pos", "user_id"}
                )
        }
)
public class Bookmark {

    @Id
    @Column(name = "bookmark_id", length = 36)
    private String bookmarkId;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "book_id", length = 36, nullable = false)
    private String bookId;

    @Column(name = "chapter_id", length = 36, nullable = false)
    private String chapterId;

    /** 当前页第一个字符在章节中的位置 */
    @Column(name = "first_word_pos", nullable = false)
    private Integer firstWordPos;

    /** 书签备注名，供列表展示 */
    @Column(name = "title", length = 255)
    private String title;

    /** 书签说明 */
    @Column(name = "note", columnDefinition = "TEXT")
    private String note;

    /** 添加时间 */
    @Column(name = "add_time")
    private LocalDateTime addTime;

    @PrePersist
    public void prePersist() {
        if (this.bookmarkId == null) {
            this.bookmarkId = UUID.randomUUID().toString();
        }
        if (this.addTime == null) {
            this.addTime = LocalDateTime.now();
        }
    }
}
