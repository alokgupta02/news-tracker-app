package com.example.newstracker.service;

import com.example.newstracker.dto.ReporterRequestDto;
import com.example.newstracker.dto.ReporterResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ReporterService {

    Page<ReporterResponseDto> getAll(Pageable pageable);

    ReporterResponseDto getById(Long id);

    ReporterResponseDto create(ReporterRequestDto dto);

    ReporterResponseDto update(Long id, ReporterRequestDto dto);

    void delete(Long id);
}
