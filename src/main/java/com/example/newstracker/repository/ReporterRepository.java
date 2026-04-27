package com.example.newstracker.repository;

import com.example.newstracker.model.Reporter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ReporterRepository extends JpaRepository<Reporter, Long> {

    boolean existsByEmail(String email);

    Page<Reporter> findAll(Pageable pageable);
}
