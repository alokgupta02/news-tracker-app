package com.example.newstracker.repository;

import com.example.newstracker.model.Article;
import com.example.newstracker.enums.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ArticleRepository extends JpaRepository<Article, Long> {

    Page<Article> findAll(Pageable pageable);

    Page<Article> findByReporterId(Long reporterId, Pageable pageable);

    Page<Article> findByStatus(ArticleStatus status, Pageable pageable);

    Page<Article> findByReporterIdAndStatus(Long reporterId, ArticleStatus status, Pageable pageable);

    long countByStatus(ArticleStatus status);

    long countByReporterId(Long reporterId);

    long countByReporterIdAndStatus(Long reporterId, ArticleStatus status);

    long countByReporterIdAndCreatedAtBetween(Long reporterId, LocalDateTime start, LocalDateTime end);

    long countByReporterIdAndStatusAndCreatedAtBetween(Long reporterId, ArticleStatus status, LocalDateTime start, LocalDateTime end);
}
