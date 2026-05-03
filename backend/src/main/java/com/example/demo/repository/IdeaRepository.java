// src/main/java/com/example/demo/repository/IdeaRepository.java
package com.example.demo.repository;

import com.example.demo.entity.Idea;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IdeaRepository extends JpaRepository<Idea, String> {
    List<Idea> findByBookIdAndUserId(String bookId, String userId);
    List<Idea> findByBookIdAndChapterIdAndUserIdOrderByStartPos(String bookId, String chapterId, String userId);
    long countByBookIdAndUserId(String bookId, String userId);
    List<Idea> findByBookIdOrderByCreateTimeDesc(String bookId);
    List<Idea> findByBookId(String bookId); // 保留兼容（如需）
}
