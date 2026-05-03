package com.example.demo.repository;

import com.example.demo.entity.IdeaLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IdeaLikeRepository extends JpaRepository<IdeaLike, Long> {
    Optional<IdeaLike> findByIdeaIdAndUserId(String ideaId, String userId);
    long countByIdeaId(String ideaId);
    void deleteByIdeaIdAndUserId(String ideaId, String userId);
}
