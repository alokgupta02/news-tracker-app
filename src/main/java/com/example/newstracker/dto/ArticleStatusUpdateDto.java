package com.example.newstracker.dto;

import com.example.newstracker.enums.ArticleStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ArticleStatusUpdateDto {

    @NotNull(message = "Status is required")
    @JsonProperty("status")
    private ArticleStatus status;
}
