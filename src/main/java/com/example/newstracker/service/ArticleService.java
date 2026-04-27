package com.example.newstracker.service;

import com.example.newstracker.dto.ArticleRequestDto;
import com.example.newstracker.dto.ArticleResponseDto;
import com.example.newstracker.enums.ArticleStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ArticleService {

    Page<ArticleResponseDto> getAll(Pageable pageable);

    ArticleResponseDto getById(Long id);

    ArticleResponseDto create(ArticleRequestDto dto);

    ArticleResponseDto update(Long id, ArticleRequestDto dto);

    void delete(Long id);

    ArticleResponseDto submitArticle(Long id);

    ArticleResponseDto updateStatus(Long id, ArticleStatus newStatus);

    Page<ArticleResponseDto> getByReporter(Long reporterId, Pageable pageable);

    Page<ArticleResponseDto> getByStatus(ArticleStatus status, Pageable pageable);
}
