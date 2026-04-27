package com.example.newstracker.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReporterPerformanceDto {

    @JsonProperty("reporter_id")
    private Long reporterId;

    @JsonProperty("reporter_name")
    private String reporterName;

    @JsonProperty("dept_name")
    private String deptName;

    @JsonProperty("total_articles")
    private long totalArticles;

    @JsonProperty("draft_count")
    private long draftCount;

    @JsonProperty("submitted_count")
    private long submittedCount;

    @JsonProperty("under_review_count")
    private long underReviewCount;

    @JsonProperty("published_count")
    private long publishedCount;

    @JsonProperty("rejected_count")
    private long rejectedCount;

    // Populated only when queried by date; null for all-time queries
    @JsonProperty("date")
    private String date;
}
