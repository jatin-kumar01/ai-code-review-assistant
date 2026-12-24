package com.jatin.codereview;

import com.jatin.codereview.exception.InvalidUploadException;
import com.jatin.codereview.service.FileExtractionService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FileExtractionServiceTest {

    private final FileExtractionService service = new FileExtractionService();

    @Test
    void extractsSupportedJavaFile() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "Hello.java", "text/plain", "class Hello {}".getBytes());
        Map<String, String> extracted = service.extractSupportedFiles(file);
        assertEquals(1, extracted.size());
        assertTrue(extracted.containsKey("Hello.java"));
    }

    @Test
    void rejectsUnsupportedExtension() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "image.png", "image/png", new byte[]{1, 2, 3});
        assertThrows(InvalidUploadException.class, () -> service.extractSupportedFiles(file));
    }
}
