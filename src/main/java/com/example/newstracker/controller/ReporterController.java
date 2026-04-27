package com.example.newstracker.controller;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.ApiResponse;
import com.example.newstracker.dto.ReporterRequestDto;
import com.example.newstracker.dto.ReporterResponseDto;
import com.example.newstracker.service.ReporterService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(AppConstants.REPORTERS_API_BASE_PATH)
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Reporter", description = "CRUD operations for Reporter")
public class ReporterController {

    private final ReporterService reporterService;

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get all reporters (paginated)")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Reporters retrieved successfully")
    })
    public ResponseEntity<ApiResponse<Page<ReporterResponseDto>>> getAll(Pageable pageable, HttpServletRequest request) {
        Page<ReporterResponseDto> data = reporterService.getAll(pageable);
        return ResponseEntity.ok(ApiResponse.success(data, "Reporters retrieved successfully", request.getRequestURI()));
    }

    @GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Get reporter by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Reporter found"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reporter not found")
    })
    public ResponseEntity<ApiResponse<ReporterResponseDto>> getById(@PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reporterService.getById(id), "Reporter found", request.getRequestURI()));
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Create a new reporter")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Reporter created"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Duplicate email")
    })
    public ResponseEntity<ApiResponse<ReporterResponseDto>> create(
            @Valid @RequestBody ReporterRequestDto dto, HttpServletRequest request) {
        ReporterResponseDto created = reporterService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Reporter created successfully", request.getRequestURI()));
    }

    @PutMapping(value = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Update an existing reporter")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Reporter updated"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reporter not found")
    })
    public ResponseEntity<ApiResponse<ReporterResponseDto>> update(
            @PathVariable Long id, @Valid @RequestBody ReporterRequestDto dto, HttpServletRequest request) {
        return ResponseEntity.ok(ApiResponse.success(reporterService.update(id, dto), "Reporter updated successfully", request.getRequestURI()));
    }

    @DeleteMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Delete reporter by ID")
    @ApiResponses({
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "204", description = "Reporter deleted"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Reporter not found")
    })
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable Long id, HttpServletRequest request) {
        reporterService.delete(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT)
                .body(ApiResponse.success(null, "Reporter deleted successfully", request.getRequestURI()));
    }
}
