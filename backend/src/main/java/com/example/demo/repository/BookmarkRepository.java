// src/main/java/com/example/demo/repository/BookmarkRepository.java
package com.example.demo.repository;

import com.example.demo.entity.Bookmark;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BookmarkRepository extends JpaRepository<Bookmark, String> {

    /** 获取某本书下当前用户的所有书签，按添加时间排序 */
    List<Bookmark> findByBookIdAndUserIdOrderByAddTimeAsc(String bookId, String userId);

    /** 用于查重：bookId + chapterId + firstWordPos + userId 唯一 */
    Optional<Bookmark> findByBookIdAndChapterIdAndFirstWordPosAndUserId(
            String bookId,
            String chapterId,
            Integer firstWordPos,
            String userId
    );

    /** 查单个书签并校验属于用户 */
    Optional<Bookmark> findByBookmarkIdAndUserId(String bookmarkId, String userId);

    /** 统计某本书当前用户的书签数量 */
    long countByBookIdAndUserId(String bookId, String userId);
}
