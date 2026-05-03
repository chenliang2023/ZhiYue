// src/main/java/com/example/demo/repository/ReadingProgressRepository.java
package com.example.demo.repository;

import com.example.demo.entity.ReadingProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReadingProgressRepository extends JpaRepository<ReadingProgress, Long> {
    Optional<ReadingProgress> findByBookIdAndUserId(String bookId, String userId);
}
