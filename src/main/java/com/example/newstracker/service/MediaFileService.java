package com.example.newstracker.service;

import com.example.newstracker.dto.MediaFileResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaFileService {

    List<MediaFileResponseDto> uploadFiles(Long articleId, List<MultipartFile> files);

    List<MediaFileResponseDto> getByArticle(Long articleId);

    MediaFileResponseDto getById(Long id);

    void delete(Long id);
}
