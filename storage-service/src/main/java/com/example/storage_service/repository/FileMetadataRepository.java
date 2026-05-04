package com.example.storage_service.repository;

import com.example.storage_service.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {
    // Thêm dòng này nè Vũ
    List<FileMetadata> findByFileTypeAndReferenceId(String fileType, Long referenceId);
    Optional<FileMetadata> findByFileName(String fileName);
}