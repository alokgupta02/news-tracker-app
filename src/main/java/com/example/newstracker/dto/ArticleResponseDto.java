package com.example.newstracker.dto;

import com.example.newstracker.enums.ArticleStatus;
import com.example.newstracker.enums.Category;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleResponseDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("title")
    private String title;

    @JsonProperty("content")
    private String content;

    @JsonProperty("source_url")
    private String sourceUrl;

    @JsonProperty("category")
    private Category category;

    @JsonProperty("status")
    private ArticleStatus status;

    @JsonProperty("reporter")
    private ReporterSummaryDto reporter;

    @JsonProperty("media_files")
    private List<MediaFileResponseDto> mediaFiles;

    @JsonProperty("created_at")
    private LocalDateTime createdAt;

    @JsonProperty("updated_at")
    private LocalDateTime updatedAt;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReporterSummaryDto {
        @JsonProperty("id")
        private Long id;
        @JsonProperty("name")
        private String name;
        @JsonProperty("dept_name")
        private String deptName;
    }
}
