package com.example.newstracker.repository;

import com.example.newstracker.model.MediaFile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MediaFileRepository extends JpaRepository<MediaFile, Long> {

    List<MediaFile> findByArticleId(Long articleId);

    void deleteByArticleId(Long articleId);
}
