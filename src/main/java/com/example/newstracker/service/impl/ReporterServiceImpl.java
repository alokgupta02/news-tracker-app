package com.example.newstracker.service.impl;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.dto.ReporterRequestDto;
import com.example.newstracker.dto.ReporterResponseDto;
import com.example.newstracker.exception.DuplicateResourceException;
import com.example.newstracker.exception.ResourceNotFoundException;
import com.example.newstracker.model.Reporter;
import com.example.newstracker.repository.ReporterRepository;
import com.example.newstracker.service.ReporterService;
import com.example.newstracker.utils.SanitizerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReporterServiceImpl implements ReporterService {

    private final ReporterRepository reporterRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<ReporterResponseDto> getAll(Pageable pageable) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getAll reporters");
        return reporterRepository.findAll(pageable).map(this::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public ReporterResponseDto getById(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "getById reporter id=" + id);
        return toDto(findOrThrow(id));
    }

    @Override
    @Transactional
    public ReporterResponseDto create(ReporterRequestDto dto) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "create reporter");
        String email = SanitizerUtil.sanitizeString(dto.getEmail());
        String name  = SanitizerUtil.sanitizeString(dto.getName());
        String phone = SanitizerUtil.sanitizeString(dto.getPhone());
        String designation = SanitizerUtil.sanitizeString(dto.getDesignation());
        String deptName    = SanitizerUtil.sanitizeString(dto.getDeptName());

        if (reporterRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(AppConstants.REPORTER_DUPLICATE + email);
        }

        Reporter reporter = Reporter.builder()
                .name(name)
                .email(email)
                .phone(phone)
                .designation(designation)
                .deptName(deptName)
                .build();

        Reporter saved = reporterRepository.save(reporter);
        log.info(AppConstants.LOG_ENTITY_SAVED + saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional
    public ReporterResponseDto update(Long id, ReporterRequestDto dto) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "update reporter id=" + id);
        Reporter existing = findOrThrow(id);

        String email = SanitizerUtil.sanitizeString(dto.getEmail());
        String name  = SanitizerUtil.sanitizeString(dto.getName());
        String phone = SanitizerUtil.sanitizeString(dto.getPhone());
        String designation = SanitizerUtil.sanitizeString(dto.getDesignation());
        String deptName    = SanitizerUtil.sanitizeString(dto.getDeptName());

        if (!existing.getEmail().equals(email) && reporterRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(AppConstants.REPORTER_DUPLICATE + email);
        }

        existing.setName(name);
        existing.setEmail(email);
        existing.setPhone(phone);
        existing.setDesignation(designation);
        existing.setDeptName(deptName);

        Reporter saved = reporterRepository.save(existing);
        log.info(AppConstants.LOG_ENTITY_SAVED + saved.getId());
        return toDto(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        log.debug(AppConstants.LOG_REQUEST_RECEIVED + "delete reporter id=" + id);
        findOrThrow(id);
        reporterRepository.deleteById(id);
        log.info(AppConstants.LOG_ENTITY_DELETED + id);
    }

    private Reporter findOrThrow(Long id) {
        return reporterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(AppConstants.REPORTER_NOT_FOUND + id));
    }

    private ReporterResponseDto toDto(Reporter r) {
        return ReporterResponseDto.builder()
                .id(r.getId())
                .name(r.getName())
                .email(r.getEmail())
                .phone(r.getPhone())
                .designation(r.getDesignation())
                .deptName(r.getDeptName())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}
