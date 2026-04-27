package com.example.newstracker.dto;

import com.example.newstracker.enums.Category;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleRequestDto {

    // Required on create; ignored on update (reporter cannot be changed after creation)
    @JsonProperty("reporter_id")
    private Long reporterId;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @JsonProperty("title")
    private String title;

    @NotBlank(message = "Content is required")
    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    @JsonProperty("content")
    private String content;

    @Size(max = 500, message = "Source URL must not exceed 500 characters")
    @JsonProperty("source_url")
    private String sourceUrl;

    @NotNull(message = "Category is required")
    @JsonProperty("category")
    private Category category;
}
