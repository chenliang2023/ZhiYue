package com.example.demo.repository;

import com.example.demo.entity.Chapter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, String> {
    
    List<Chapter> findByBookIdOrderByChapterOrder(String bookId);
    
    Optional<Chapter> findByBookIdAndChapterOrder(String bookId, Integer chapterOrder);
    
    @Query("SELECT c FROM Chapter c WHERE c.bookId = :bookId AND c.chapterId = :chapterId")
    Optional<Chapter> findByBookIdAndChapterId(@Param("bookId") String bookId, @Param("chapterId") String chapterId);
    
    @Query("SELECT c FROM Chapter c WHERE c.bookId = :bookId AND c.chapterOrder = :currentOrder - 1")
    Optional<Chapter> findPreviousChapter(@Param("bookId") String bookId, @Param("currentOrder") Integer currentOrder);
    
    @Query("SELECT c FROM Chapter c WHERE c.bookId = :bookId AND c.chapterOrder = :currentOrder + 1")
    Optional<Chapter> findNextChapter(@Param("bookId") String bookId, @Param("currentOrder") Integer currentOrder);
    
    @Query("SELECT c FROM Chapter c WHERE c.bookId = :bookId AND (LOWER(c.contentText) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(c.chapterTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))) ORDER BY c.chapterOrder")
    List<Chapter> searchChaptersByKeyword(@Param("bookId") String bookId, @Param("keyword") String keyword);
}