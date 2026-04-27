package com.example.newstracker.service.impl;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.ArticleRequestDto;
import com.example.newstracker.dto.ArticleResponseDto;
import com.example.newstracker.dto.MediaFileResponseDto;
import com.example.newstracker.exception.InvalidStatusTransitionException;
import com.example.newstracker.exception.ResourceNotFoundException;
import com.example.newstracker.model.Article;
import com.example.newstracker.enums.ArticleStatus;
import com.example.newstracker.model.Reporter;
import com.example.newstracker.repository.ArticleRepository;
import com.example.newstracker.repository.ReporterRepository;
import com.example.newstracker.service.ArticleService;
import com.example.newstracker.utils.SanitizerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleRepository  articleRepository;
    private final ReporterRepository reporterRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponseDto> getAll(Pageable pageable) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getAll articles");
        return articleRepository.findAll(pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ArticleResponseDto getById(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getById article id=" + id);
        return toDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public ArticleResponseDto create(ArticleRequestDto dto) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "create article");

        if (dto.getReporterId() == null) {
            throw new ResourceNotFoundException("reporter_id is required to create an article");
        }

        String title    = SanitizerUtil.sanitizeString(dto.getTitle());
        String content  = SanitizerUtil.sanitizeString(dto.getContent());
        String sourceUrl = SanitizerUtil.sanitizeString(dto.getSourceUrl());

        Reporter reporter = reporterRepository.findById(dto.getReporterId())
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.REPORTER_NOT_FOUND + dto.getReporterId()));

        Article article = Article.builder()
                .title(title)
                .content(content)
                .sourceUrl(sourceUrl)
                .category(dto.getCategory())
                .status(ArticleStatus.DRAFT)
                .reporter(reporter)
                .build();

        Article saved = articleRepository.save(article);
        log.info(AppConstants.LOG_ENTITY_SAVED + saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional
    public ArticleResponseDto update(Long id, ArticleRequestDto dto) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "update article id=" + id);
        Article existing = findOrThrow(id);

        if (existing.getStatus() != ArticleStatus.DRAFT && existing.getStatus() != ArticleStatus.REJECTED) {
            throw new InvalidStatusTransitionException(
                "Article can only be edited when in DRAFT or REJECTED status. Current status: " + existing.getStatus());
        }

        String title     = SanitizerUtil.sanitizeString(dto.getTitle());
        String content   = SanitizerUtil.sanitizeString(dto.getContent());
        String sourceUrl = SanitizerUtil.sanitizeString(dto.getSourceUrl());

        existing.setTitle(title);
        existing.setContent(content);
        existing.setSourceUrl(sourceUrl);
        existing.setCategory(dto.getCategory());

        Article saved = articleRepository.save(existing);
        log.info(AppConstants.LOG_ENTITY_SAVED + saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "delete article id=" + id);
        Article article = findOrThrow(id);
        if (article.getStatus() != ArticleStatus.DRAFT) {
            throw new InvalidStatusTransitionException("Only DRAFT articles can be deleted");
        }
        articleRepository.deleteById(id);
        log.info(AppConstants.LOG_ENTITY_DELETED + id);
    }

    @Override
    @Transactional
    public ArticleResponseDto submitArticle(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "submitArticle id=" + id);
        Article article = findOrThrow(id);

        if (article.getStatus() != ArticleStatus.DRAFT) {
            throw new InvalidStatusTransitionException(
                "Only DRAFT articles can be submitted. Current status: " + article.getStatus());
        }

        article.setStatus(ArticleStatus.SUBMITTED);
        Article saved = articleRepository.save(article);
        log.info("Article submitted with id: " + saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional
    public ArticleResponseDto updateStatus(Long id, ArticleStatus newStatus) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "updateStatus article id=" + id + " -> " + newStatus);
        Article article = findOrThrow(id);
        validateTransition(article.getStatus(), newStatus);
        article.setStatus(newStatus);
        Article saved = articleRepository.save(article);
        log.info("Article status updated to " + newStatus + " for id: " + saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponseDto> getByReporter(Long reporterId, Pageable pageable) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getByReporter reporterId=" + reporterId);
        if (!reporterRepository.existsById(reporterId)) {
            throw new ResourceNotFoundException(AppConstants.REPORTER_NOT_FOUND + reporterId);
        }
        return articleRepository.findByReporterId(reporterId, pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ArticleResponseDto> getByStatus(ArticleStatus status, Pageable pageable) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getByStatus status=" + status);
        return articleRepository.findByStatus(status, pageable).map(this::toDto);
    }

    private void validateTransition(ArticleStatus current, ArticleStatus next) {
        boolean valid = switch (next) {
            case UNDER_REVIEW -> current == ArticleStatus.SUBMITTED;
            case PUBLISHED    -> current == ArticleStatus.UNDER_REVIEW;
            case REJECTED     -> current == ArticleStatus.UNDER_REVIEW;
            case DRAFT        -> current == ArticleStatus.REJECTED;
            default           -> false;
        };
        if (!valid) {
            throw new InvalidStatusTransitionException(
                "Cannot transition article from " + current + " to " + next);
        }
    }

    private Article findOrThrow(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.ARTICLE_NOT_FOUND + id));
    }

    private ArticleResponseDto toDto(Article a) {
        List<MediaFileResponseDto> mediaFileDtos = a.getMediaFiles() == null ? List.of() :
                a.getMediaFiles().stream().map(mf -> MediaFileResponseDto.builder()
                        .id(mf.getId())
                        .fileName(mf.getFileName())
                        .fileType(mf.getFileType())
                        .fileSize(mf.getFileSize())
                        .storagePath(mf.getStoragePath())
                        .articleId(a.getId())
                        .uploadedAt(mf.getCreatedAt())
                        .build()).toList();

        return ArticleResponseDto.builder()
                .id(a.getId())
                .title(a.getTitle())
                .content(a.getContent())
                .sourceUrl(a.getSourceUrl())
                .category(a.getCategory())
                .status(a.getStatus())
                .reporter(ArticleResponseDto.ReporterSummaryDto.builder()
                        .id(a.getReporter().getId())
                        .name(a.getReporter().getName())
                        .deptName(a.getReporter().getDeptName())
                        .build())
                .mediaFiles(mediaFileDtos)
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .build();
    }
}
