package com.example.newstracker.service;

import com.example.newstracker.dto.DashboardSummaryDto;
import com.example.newstracker.dto.ReporterPerformanceDto;

import java.time.LocalDate;
import java.util.List;

public interface DashboardService {

    DashboardSummaryDto getSummary();

    List<ReporterPerformanceDto> getReporterPerformance();

    List<ReporterPerformanceDto> getReporterPerformanceByDate(LocalDate date);
}
