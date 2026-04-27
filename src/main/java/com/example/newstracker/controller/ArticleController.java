package com.example.newstracker.controller;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.ApiResponse;
import com.example.newstracker.dto.ArticleRequestDto;
import com.example.newstracker.dto.ArticleResponseDto;
import com.example.newstracker.dto.ArticleStatusUpdateDto;
import com.example.newstracker.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.newstracker.enums.ArticleStatus;

@RestController
@RequestMapping(AppConstants.ARTICLES_API_BASE_PATH)
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Article", description = "CRUD operations for Article")
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get all articles (paginated)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Articles retrieved successfully")
    })
    public ResponseEntity<ApiResponse<Page<ArticleResponseDto>>> getAll(Pageable pageable, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getAll(pageable), "Articles retrieved successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get article by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Article found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<ApiResponse<ArticleResponseDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(articleService.getById(id), "Article found", request.getRequestURI()));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new article (saved as DRAFT)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Article created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reporter not found")
    })
    public ResponseEntity<ApiResponse<ArticleResponseDto>> create(
            @Valid @RequestBody ArticleRequestDto dto, HttpServletRequest request) {
        ArticleResponseDto created = articleService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Article created successfully", request.getRequestURI()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update an existing article (only DRAFT or REJECTED)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Article updated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid status transition"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<ApiResponse<ArticleResponseDto>> update(
            @PathVariable Long id, @Valid @RequestBody ArticleRequestDto dto, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(articleService.update(id, dto), "Article updated successfully", request.getRequestURI()));
    }

    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Delete article by ID (only DRAFT)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Article deleted"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Article not found")
    })
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, HttpServletRequest request) {
        articleService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "Article deleted successfully", request.getRequestURI()));
    }

    @PatchMapping(value = "/{id}/submit", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Submit article for review (DRAFT -> SUBMITTED)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Article submitted"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid status transition")
    })
    public ResponseEntity<ApiResponse<ArticleResponseDto>> submit(@PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(articleService.submitArticle(id), "Article submitted successfully", request.getRequestURI()));
    }

    @PatchMapping(value = "/{id}/status", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update article status (admin)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Status updated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid transition")
    })
    public ResponseEntity<ApiResponse<ArticleResponseDto>> updateStatus(
            @PathVariable Long id, @Valid @RequestBody ArticleStatusUpdateDto dto, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                articleService.updateStatus(id, dto.getStatus()), "Status updated successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/reporter/{reporterId}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get all articles by reporter ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Articles retrieved"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reporter not found")
    })
    public ResponseEntity<ApiResponse<Page<ArticleResponseDto>>> getByReporter(
            @PathVariable Long reporterId, Pageable pageable, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                articleService.getByReporter(reporterId, pageable), "Articles retrieved successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/status/{status}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get articles by status")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Articles retrieved")
    })
    public ResponseEntity<ApiResponse<Page<ArticleResponseDto>>> getByStatus(
            @PathVariable ArticleStatus status, Pageable pageable, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                articleService.getByStatus(status, pageable), "Articles retrieved successfully", request.getRequestURI()));
    }
}
