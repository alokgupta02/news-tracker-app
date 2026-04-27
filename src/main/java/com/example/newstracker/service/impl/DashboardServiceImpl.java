package com.example.newstracker.service.impl;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.DashboardSummaryDto;
import com.example.newstracker.dto.ReporterPerformanceDto;
import com.example.newstracker.enums.ArticleStatus;
import com.example.newstracker.model.Reporter;
import com.example.newstracker.repository.ArticleRepository;
import com.example.newstracker.repository.ReporterRepository;
import com.example.newstracker.service.DashboardService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final ArticleRepository  articleRepository;
    private final ReporterRepository reporterRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryDto getSummary() {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getDashboardSummary");
        return DashboardSummaryDto.builder()
                .totalArticles(articleRepository.count())
                .draftCount(articleRepository.countByStatus(ArticleStatus.DRAFT))
                .submittedCount(articleRepository.countByStatus(ArticleStatus.SUBMITTED))
                .underReviewCount(articleRepository.countByStatus(ArticleStatus.UNDER_REVIEW))
                .publishedCount(articleRepository.countByStatus(ArticleStatus.PUBLISHED))
                .rejectedCount(articleRepository.countByStatus(ArticleStatus.REJECTED))
                .totalReporters(reporterRepository.count())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporterPerformanceDto> getReporterPerformance() {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getReporterPerformance all-time");
        return reporterRepository.findAll().stream()
                .map(r -> buildPerformance(r, null, null, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReporterPerformanceDto> getReporterPerformanceByDate(LocalDate date) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getReporterPerformanceByDate date=" + date);
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end   = date.plusDays(1).atStartOfDay();
        return reporterRepository.findAll().stream()
                .map(r -> buildPerformance(r, start, end, date.toString()))
                .toList();
    }

    private ReporterPerformanceDto buildPerformance(Reporter r, LocalDateTime start, LocalDateTime end, String dateLabel) {
        Long id = r.getId();
        boolean byDate = start != null;

        long total        = byDate ? articleRepository.countByReporterIdAndCreatedAtBetween(id, start, end)          : articleRepository.countByReporterId(id);
        long draft        = byDate ? articleRepository.countByReporterIdAndStatusAndCreatedAtBetween(id, ArticleStatus.DRAFT,        start, end) : articleRepository.countByReporterIdAndStatus(id, ArticleStatus.DRAFT);
        long submitted    = byDate ? articleRepository.countByReporterIdAndStatusAndCreatedAtBetween(id, ArticleStatus.SUBMITTED,    start, end) : articleRepository.countByReporterIdAndStatus(id, ArticleStatus.SUBMITTED);
        long underReview  = byDate ? articleRepository.countByReporterIdAndStatusAndCreatedAtBetween(id, ArticleStatus.UNDER_REVIEW, start, end) : articleRepository.countByReporterIdAndStatus(id, ArticleStatus.UNDER_REVIEW);
        long published    = byDate ? articleRepository.countByReporterIdAndStatusAndCreatedAtBetween(id, ArticleStatus.PUBLISHED,    start, end) : articleRepository.countByReporterIdAndStatus(id, ArticleStatus.PUBLISHED);
        long rejected     = byDate ? articleRepository.countByReporterIdAndStatusAndCreatedAtBetween(id, ArticleStatus.REJECTED,     start, end) : articleRepository.countByReporterIdAndStatus(id, ArticleStatus.REJECTED);

        return ReporterPerformanceDto.builder()
                .reporterId(id)
                .reporterName(r.getName())
                .deptName(r.getDeptName())
                .totalArticles(total)
                .draftCount(draft)
                .submittedCount(submitted)
                .underReviewCount(underReview)
                .publishedCount(published)
                .rejectedCount(rejected)
                .date(dateLabel)
                .build();
    }
}
