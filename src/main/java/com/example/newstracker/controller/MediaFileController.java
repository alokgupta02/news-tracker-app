package com.example.newstracker.controller;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.ApiResponse;
import com.example.newstracker.dto.MediaFileResponseDto;
import com.example.newstracker.service.MediaFileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping(AppConstants.MEDIA_API_BASE_PATH)
@Slf4j
@RequiredArgsConstructor
@Tag(name = "MediaFile", description = "CRUD operations for MediaFile")
public class MediaFileController {

    private final MediaFileService mediaFileService;

    @PostMapping(value = "/articles/{articleId}",
                 consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
                 produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Upload media files to an article (JPEG, PNG, PDF, DOCX ≤5MB; MP4 ≤100MB)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Files uploaded"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid file type or size"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<ApiResponse<List<MediaFileResponseDto>>> uploadFiles(
            @PathVariable Long articleId,
            @RequestParam("files") List<MultipartFile> files,
            HttpServletRequest request) {
        List<MediaFileResponseDto> uploaded = mediaFileService.uploadFiles(articleId, files);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(uploaded, "Files uploaded successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/articles/{articleId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get all media files for an article")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Media files retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<ApiResponse<List<MediaFileResponseDto>>> getByArticle(
            @PathVariable Long articleId, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                mediaFileService.getByArticle(articleId), "Media files retrieved successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get media file by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Media file found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Media file not found")
    })
    public ResponseEntity<ApiResponse<MediaFileResponseDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                mediaFileService.getById(id), "Media file found", request.getRequestURI()));
    }

    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Delete media file by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Media file deleted"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Media file not found")
    })
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, HttpServletRequest request) {
        mediaFileService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "Media file deleted successfully", request.getRequestURI()));
    }
}
