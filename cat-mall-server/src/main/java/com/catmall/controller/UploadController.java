package com.catmall.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import com.catmall.common.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/upload")
@RequiredArgsConstructor
public class UploadController {

    @Value("${app.upload-path:./uploads}")
    private String uploadPath;

    /**
     * Upload an image file, returns the URL of the uploaded file.
     */
    @PostMapping("/image")
    @SaCheckLogin
    public Result<Map<String, String>> uploadImage(@RequestParam MultipartFile file) {
        if (file.isEmpty()) {
            return Result.fail("File is empty");
        }

        // Generate a unique filename
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID().toString() + extension;

        try {
            // Ensure the upload directory exists
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Save the file
            File destFile = new File(uploadDir.toFile(), uniqueFilename);
            file.transferTo(destFile);

            String url = "/uploads/" + uniqueFilename;
            log.info("File uploaded successfully: {}", url);
            return Result.ok(Collections.singletonMap("url", url));
        } catch (IOException e) {
            log.error("Failed to upload file", e);
            return Result.fail("File upload failed: " + e.getMessage());
        }
    }
}
