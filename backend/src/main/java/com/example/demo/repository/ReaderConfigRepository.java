package com.example.demo.repository;

import com.example.demo.entity.ReaderConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReaderConfigRepository extends JpaRepository<ReaderConfig, Long> {
    // 由于我们只需要一个全局配置，可以限制只返回第一个配置
    Optional<ReaderConfig> findFirstByOrderByIdAsc();
}