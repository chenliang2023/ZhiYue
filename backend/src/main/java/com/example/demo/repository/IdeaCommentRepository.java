// language: java
// 文件: src/main/java/com/example/demo/repository/IdeaCommentRepository.java
package com.example.demo.repository;

import com.example.demo.entity.IdeaComment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface IdeaCommentRepository extends JpaRepository<IdeaComment, String> {
    Page<IdeaComment> findByIdeaIdOrderByCreateTimeDesc(String ideaId, Pageable pageable);

    @Query("select c from IdeaComment c where c.ideaId = :ideaId and c.visibility = com.example.demo.entity.Visibility.PUBLIC order by c.createTime desc")
    Page<IdeaComment> findPublicByIdeaId(@Param("ideaId") String ideaId, Pageable pageable);

    @Query("select c from IdeaComment c where c.ideaId = :ideaId and (c.visibility = com.example.demo.entity.Visibility.PUBLIC or c.userId = :userId) order by c.createTime desc")
    Page<IdeaComment> findVisibleByIdeaId(@Param("ideaId") String ideaId, @Param("userId") String userId, Pageable pageable);

    long countByIdeaId(String ideaId);
}
