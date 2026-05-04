package com.example.storage_service.entity;

import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "file_metadata")
@Data
public class FileMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;      // Tên file UUID đã lưu
    private String originalName;  // Tên file gốc người dùng chọn
    private String fileType;      // products, brands, categories...
    private Long fileSize;        // Dung lượng file
    private LocalDateTime uploadDate = LocalDateTime.now();
    private Long referenceId;
}