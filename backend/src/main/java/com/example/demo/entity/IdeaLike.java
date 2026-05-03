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
@Table(
        name = "idea_like",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_idea_user", columnNames = {"idea_id", "user_id"})
        }
)
public class IdeaLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "idea_id", length = 36, nullable = false)
    private String ideaId;

    @Column(name = "user_id", length = 36, nullable = false)
    private String userId;

    @Column(name = "create_time")
    private LocalDateTime createTime;

    @PrePersist
    public void prePersist() {
        if (this.createTime == null) {
            this.createTime = LocalDateTime.now();
        }
    }
}
