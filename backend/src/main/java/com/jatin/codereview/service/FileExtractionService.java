package com.jatin.codereview.service;

import com.jatin.codereview.exception.InvalidUploadException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service
public class FileExtractionService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".java", ".js", ".ts", ".py", ".sql", ".xml", ".yml");
    private static final Set<String> IGNORED_SEGMENTS = Set.of("node_modules/", "target/", "build/", ".git/", "dist/");

    public Map<String, String> extractSupportedFiles(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidUploadException("Uploaded file is empty.");
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "upload.java";
        Map<String, String> result = new LinkedHashMap<>();

        if (originalName.toLowerCase().endsWith(".zip")) {
            try (ZipInputStream zis = new ZipInputStream(file.getInputStream())) {
                ZipEntry entry;
                while ((entry = zis.getNextEntry()) != null) {
                    String name = entry.getName().replace("\\", "/");
                    if (entry.isDirectory() || name.contains("..") || shouldIgnore(name) || !isSupported(name)) {
                        continue;
                    }
                    result.put(name, new String(zis.readAllBytes(), StandardCharsets.UTF_8));
                }
            } catch (IOException e) {
                throw new InvalidUploadException("Failed to extract ZIP archive.");
            }
        } else if (isSupported(originalName)) {
            try {
                result.put(originalName, new String(file.getBytes(), StandardCharsets.UTF_8));
            } catch (IOException e) {
                throw new InvalidUploadException("Failed to read uploaded file.");
            }
        } else {
            throw new InvalidUploadException("Unsupported file type: " + originalName);
        }

        if (result.isEmpty()) {
            throw new InvalidUploadException("No supported source files found in upload.");
        }
        return result;
    }

    private boolean isSupported(String path) {
        String lower = path.toLowerCase();
        return ALLOWED_EXTENSIONS.stream().anyMatch(lower::endsWith);
    }

    private boolean shouldIgnore(String path) {
        String lower = path.toLowerCase();
        return IGNORED_SEGMENTS.stream().anyMatch(lower::contains);
    }
}
