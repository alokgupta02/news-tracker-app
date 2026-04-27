package com.example.newstracker.service.impl;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.MediaFileResponseDto;
import com.example.newstracker.exception.ResourceNotFoundException;
import com.example.newstracker.model.Article;
import com.example.newstracker.enums.FileType;
import com.example.newstracker.model.MediaFile;
import com.example.newstracker.repository.ArticleRepository;
import com.example.newstracker.repository.MediaFileRepository;
import com.example.newstracker.service.MediaFileService;
import com.example.newstracker.utils.FileStorageUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class MediaFileServiceImpl implements MediaFileService {

    private final MediaFileRepository mediaFileRepository;
    private final ArticleRepository   articleRepository;
    private final FileStorageUtil     fileStorageUtil;

    @Override
    @Transactional
    public List<MediaFileResponseDto> uploadFiles(Long articleId, List<MultipartFile> files) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "uploadFiles articleId=" + articleId);

        Article article = articleRepository.findById(articleId)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.ARTICLE_NOT_FOUND + articleId));

        List<MediaFileResponseDto> results = new ArrayList<>();

        for (MultipartFile file : files) {
            FileType fileType    = fileStorageUtil.validateAndResolveType(file);
            String storagePath   = fileStorageUtil.storeFile(articleId, file);

            MediaFile mediaFile = MediaFile.builder()
                    .fileName(file.getOriginalFilename())
                    .fileType(fileType)
                    .fileSize(file.getSize())
                    .storagePath(storagePath)
                    .article(article)
                    .build();

            MediaFile saved = mediaFileRepository.save(mediaFile);
            log.info(AppConstants.LOG_ENTITY_SAVED + saved.getId());
            results.add(toDto(saved));
        }

        return results;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MediaFileResponseDto> getByArticle(Long articleId) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getByArticle articleId=" + articleId);
        if (!articleRepository.existsById(articleId)) {
            throw new ResourceNotFoundException(AppConstants.ARTICLE_NOT_FOUND + articleId);
        }
        return mediaFileRepository.findByArticleId(articleId).stream().map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MediaFileResponseDto getById(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getById mediaFile id=" + id);
        return toDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "delete mediaFile id=" + id);
        MediaFile mediaFile = findOrThrow(id);
        fileStorageUtil.deleteFile(mediaFile.getStoragePath());
        mediaFileRepository.deleteById(id);
        log.info(AppConstants.LOG_ENTITY_DELETED + id);
    }

    private MediaFile findOrThrow(Long id) {
        return mediaFileRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.MEDIA_FILE_NOT_FOUND + id));
    }

    private MediaFileResponseDto toDto(MediaFile mf) {
        return MediaFileResponseDto.builder()
                .id(mf.getId())
                .fileName(mf.getFileName())
                .fileType(mf.getFileType())
                .fileSize(mf.getFileSize())
                .storagePath(mf.getStoragePath())
                .articleId(mf.getArticle().getId())
                .uploadedAt(mf.getCreatedAt())
                .build();
    }
}
