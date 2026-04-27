package com.example.newstracker.dto;

import com.example.newstracker.enums.FileType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MediaFileResponseDto {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("file_name")
    private String fileName;

    @JsonProperty("file_type")
    private FileType fileType;

    @JsonProperty("file_size")
    private Long fileSize;

    @JsonProperty("storage_path")
    private String storagePath;

    @JsonProperty("article_id")
    private Long articleId;

    @JsonProperty("uploaded_at")
    private LocalDateTime uploadedAt;
}
