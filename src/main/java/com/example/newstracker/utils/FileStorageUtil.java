package com.example.newstracker.utils;

import com.example.newstracker.constant.AppConstants;
import com.example.newstracker.exception.InvalidFileException;
import com.example.newstracker.enums.FileType;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Map;
import java.util.UUID;

@Component
public class FileStorageUtil {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    private static final Map<String, FileType> MIME_TO_FILE_TYPE = Map.of(
        "image/jpeg",                                                                          FileType.JPEG,
        "image/png",                                                                           FileType.PNG,
        "application/pdf",                                                                     FileType.PDF,
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",             FileType.DOCX,
        "video/mp4",                                                                           FileType.MP4
    );

    private static final Map<FileType, Long> FILE_TYPE_MAX_SIZE = Map.of(
        FileType.JPEG, AppConstants.MAX_FILE_SIZE_BYTES,
        FileType.PNG,  AppConstants.MAX_FILE_SIZE_BYTES,
        FileType.PDF,  AppConstants.MAX_FILE_SIZE_BYTES,
        FileType.DOCX, AppConstants.MAX_FILE_SIZE_BYTES,
        FileType.MP4,  AppConstants.MAX_VIDEO_SIZE_BYTES
    );

    public FileType validateAndResolveType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !MIME_TO_FILE_TYPE.containsKey(contentType)) {
            throw new InvalidFileException(
                "Unsupported file type: " + contentType + ". Allowed: JPEG, PNG, PDF, DOCX, MP4");
        }
        FileType fileType = MIME_TO_FILE_TYPE.get(contentType);
        long maxSize = FILE_TYPE_MAX_SIZE.get(fileType);
        if (file.getSize() > maxSize) {
            throw new InvalidFileException(
                "File '" + file.getOriginalFilename() + "' exceeds the " +
                (maxSize / (1024 * 1024)) + " MB size limit for type " + fileType);
        }
        return fileType;
    }

    public String storeFile(Long articleId, MultipartFile file) {
        try {
            String articleDir = uploadDir + File.separator + "articles" + File.separator + articleId;
            Path dirPath = Paths.get(articleDir);
            Files.createDirectories(dirPath);
            String uniqueFilename = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path targetPath = dirPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath.toString();
        } catch (IOException e) {
            throw new InvalidFileException("Failed to store file: " + e.getMessage());
        }
    }

    public void deleteFile(String storagePath) {
        try {
            Path path = Paths.get(storagePath);
            Files.deleteIfExists(path);
        } catch (IOException e) {
            // Log but don't fail — file may have already been removed
        }
    }
}
