package com.example.newstracker.controller;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.ApiResponse;
import com.example.newstracker.dto.DashboardSummaryDto;
import com.example.newstracker.dto.ReporterPerformanceDto;
import com.example.newstracker.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(AppConstants.DASHBOARD_API_BASE_PATH)
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Admin dashboard and reporting APIs")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping(value = "/summary", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get overall article submission summary (total, published, pending, rejected)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Summary retrieved successfully")
    })
    public ResponseEntity<ApiResponse<DashboardSummaryDto>> getSummary(HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                dashboardService.getSummary(), "Dashboard summary retrieved successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/reporter-performance", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get per-reporter performance. Add ?date=YYYY-MM-DD for a specific day, omit for all-time.")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Performance data retrieved successfully")
    })
    public ResponseEntity<ApiResponse<List<ReporterPerformanceDto>>> getReporterPerformance(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            HttpServletRequest request) {

        List<ReporterPerformanceDto> result = date != null
                ? dashboardService.getReporterPerformanceByDate(date)
                : dashboardService.getReporterPerformance();

        String message = date != null
                ? "Reporter performance for " + date + " retrieved successfully"
                : "All-time reporter performance retrieved successfully";

        return ResponseEntity.ok(ApiResponse.success(result, message, request.getRequestURI()));
    }
}
