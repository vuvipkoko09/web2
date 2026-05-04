package com.example.storage_service.controller;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.example.storage_service.entity.FileMetadata;
import com.example.storage_service.repository.FileMetadataRepository;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/storage")
public class StorageController {

    @Value("${storage.upload-dir}")
    private String uploadDir;

    @Autowired
    private FileMetadataRepository fileMetadataRepository;

    private final Cloudinary cloudinary = new Cloudinary(ObjectUtils.asMap(
        "cloud_name", "dhrgphjh5",
        "api_key", "799111933656227",
        "api_secret", "uOCx06jqqpZMX6JIQN8Sm5HIRu4"
    ));

    /**
     * API Upload File: Upload lên Cloudinary
     */
    @PostMapping("/upload/{type}/{refId}")
    public ResponseEntity<?> uploadFile(
            @PathVariable String type,
            @PathVariable Long refId,
            @RequestParam("file") MultipartFile file) {
        
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("File không được để trống!");
        }

        try {
            log.info("Bắt đầu upload file: {} lên Cloudinary, folder: ecommerce/{}", file.getOriginalFilename(), type);

            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.asMap(
                    "folder", "ecommerce/" + type
            ));
            
            String cloudinaryUrl = uploadResult.get("secure_url").toString();
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());

            FileMetadata metadata = new FileMetadata();
            metadata.setFileName(cloudinaryUrl);
            metadata.setOriginalName(originalFileName);
            metadata.setFileType(type);
            metadata.setReferenceId(refId);
            metadata.setFileSize(file.getSize());
            fileMetadataRepository.save(metadata);

            log.info("Upload thành công: {}", cloudinaryUrl);

            return ResponseEntity.ok(cloudinaryUrl);
            
        } catch (Exception e) {
            log.error("Lỗi upload file lên Cloudinary: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body("Lỗi upload: " + e.getMessage());
        }
    }

    /**
     * API Đọc file: Trả về Resource để hiển thị ảnh
     */
    @GetMapping("/images/**")
    public ResponseEntity<Resource> getFile(HttpServletRequest request) {
        try {
            // Lấy phần path sau /images/ (vd: products/abc.jpg)
            String fullPath = request.getRequestURI().split("/images/")[1];
            Path filePath = getBaseUploadPath().resolve(fullPath).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() || resource.isReadable()) {
                // Tự động xác định kiểu file (png, jpg, webp...)
                String contentType = request.getServletContext().getMimeType(filePath.toString());
                if (contentType == null) contentType = "application/octet-stream";

                return ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(contentType))
                        .body(resource);
            }
        } catch (MalformedURLException e) {
            log.error("Lỗi đường dẫn file: ", e);
        }
        return ResponseEntity.notFound().build();
    }

    /**
     * API Xóa file vật lý và DB
     */
    @DeleteMapping("/delete/**")
    public ResponseEntity<?> deleteFile(HttpServletRequest request) {
        try {
            // Lấy phần path sau /delete/ (vd: products/abc.jpg)
            String fullPath = request.getRequestURI().split("/delete/")[1];
            Path filePath = getBaseUploadPath().resolve(fullPath).normalize();
            
            // Xóa file vật lý khỏi ổ cứng
            if (Files.deleteIfExists(filePath)) {
                log.info("Đã xóa file vật lý: {}", fullPath);
                
                // Lấy fileName (abc.jpg) để tìm trong DB
                String fileName = Paths.get(fullPath).getFileName().toString();
                fileMetadataRepository.findByFileName(fileName)
                    .ifPresent(metadata -> {
                        fileMetadataRepository.delete(metadata);
                        log.info("Đã xóa metadata DB của: {}", fileName);
                    });
                
                return ResponseEntity.ok("Deleted");
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("Lỗi xóa file: ", e);
            return ResponseEntity.internalServerError().body("Không thể xóa file: " + e.getMessage());
        }
    }

    /**
     * Hàm hỗ trợ: Tìm đúng thư mục uploads dù đang ở folder cha hay folder con
     */
    private Path getBaseUploadPath() {
        Path root = Paths.get("").toAbsolutePath();
        // Nếu đang ở folder cha của Microservices, chui vào storage-service (nếu cần)
        // Hoặc cứ để nó lưu ở folder cha như bạn thấy cũng được, rất tiện backup
        return root.resolve(uploadDir).normalize();
    }
}