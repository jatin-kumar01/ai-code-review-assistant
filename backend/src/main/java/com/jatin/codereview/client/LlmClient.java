//package com.jatin.codereview.client;
//
//import com.jatin.codereview.entity.CodeSubmission;
//import com.jatin.codereview.entity.ReviewFinding;
//import com.jatin.codereview.entity.SourceFile;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import java.util.ArrayList;
//import java.util.List;
//
//@Component
//public class LlmClient {
//
//    private final String apiKey;
//
//    public LlmClient(@Value("${app.llm.api-key:}") String apiKey) {
//        this.apiKey = apiKey;
//    }
//
//    public List<ReviewFinding> analyzeCode(CodeSubmission submission, SourceFile file) {
//        List<ReviewFinding> findings = new ArrayList<>();
//        // Plug in RestClient/WebClient call to OpenAI / Gemini API using apiKey here.
//        ReviewFinding placeholder = new ReviewFinding();
//        placeholder.setSubmission(submission);
//        placeholder.setSourceTool("AI");
//        placeholder.setCategory("PERFORMANCE");
//        placeholder.setSeverity("LOW");
//        placeholder.setFileName(file.getFileName());
//        placeholder.setMessage(apiKey.isBlank()
//                ? "AI review skipped (configure app.llm.api-key to enable live LLM feedback)."
//                : "AI analysis completed for " + file.getFileName());
//        placeholder.setSuggestion("Review method complexity and add unit tests for edge cases.");
//        findings.add(placeholder);
//        return findings;
//    }
//}
package com.jatin.codereview.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class LlmClient {

    private static final Logger log = LoggerFactory.getLogger(LlmClient.class);

    private static final Set<String> VALID_SEVERITIES = Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private static final Set<String> VALID_CATEGORIES = Set.of(
            "BUG", "SECURITY", "PERFORMANCE", "CODE_SMELL", "STYLE", "MAINTAINABILITY", "DOCUMENTATION"
    );

    private final String apiKey;
    private final String model;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public LlmClient(
            @Value("${app.llm.api-key:}") String apiKey,
            @Value("${app.llm.model:gemini-2.5-flash}") String model,
            ObjectMapper objectMapper) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = (model == null || model.isBlank()) ? "gemini-2.5-flash" : model.trim();
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com")
                .build();
    }

    public List<ReviewFinding> analyzeCode(CodeSubmission submission, SourceFile file) {
        if (apiKey.isBlank()) {
            return List.of(buildFallbackFinding(
                    submission,
                    file,
                    "PERFORMANCE",
                    "LOW",
                    "AI review skipped (configure app.llm.api-key to enable live LLM feedback).",
                    "Set GEMINI_API_KEY or app.llm.api-key in application-local.yml."
            ));
        }

        try {
            String prompt = buildPrompt(file);
            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(
                            Map.of("parts", List.of(Map.of("text", prompt)))
                    ),
                    "generationConfig", Map.of(
                            "temperature", 0.2,
                            "responseMimeType", "application/json"
                    )
            );

            String rawResponse = restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/v1beta/models/{model}:generateContent")
                            .queryParam("key", apiKey)
                            .build(model))
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            List<ReviewFinding> parsed = parseFindings(submission, file, rawResponse);
            if (!parsed.isEmpty()) {
                return parsed;
            }

            return List.of(buildFallbackFinding(
                    submission,
                    file,
                    "DOCUMENTATION",
                    "LOW",
                    "AI review completed with no additional issues found for " + file.getFileName() + ".",
                    "Code looks clean; add Javadoc and unit tests for edge cases."
            ));
        } catch (Exception ex) {
            log.warn("Gemini API call failed for file {}: {}", file.getFileName(), ex.getMessage());
            return List.of(buildFallbackFinding(
                    submission,
                    file,
                    "PERFORMANCE",
                    "LOW",
                    "AI review fallback triggered (" + abbreviate(ex.getMessage()) + ").",
                    "Verify GEMINI_API_KEY, model availability, and network access, then retry."
            ));
        }
    }

    private String buildPrompt(SourceFile file) {
        String content = file.getContent() == null ? "" : file.getContent();
        if (content.length() > 12000) {
            content = content.substring(0, 12000) + "\n// ... truncated for review ...";
        }
        return """
                You are a senior Java code reviewer. Review the following file and return ONLY a JSON array
                (no markdown fences) of up to 6 concise findings. Each object must have:
                - "lineNumber": integer (or 1 if unknown)
                - "severity": one of LOW, MEDIUM, HIGH, CRITICAL
                - "category": one of BUG, SECURITY, PERFORMANCE, CODE_SMELL, STYLE, MAINTAINABILITY, DOCUMENTATION
                - "message": short explanation of the issue
                - "suggestion": actionable fix or refactoring tip

                File: %s
                ```java
                %s
                ```
                """.formatted(file.getFileName(), content);
    }

    private List<ReviewFinding> parseFindings(CodeSubmission submission, SourceFile file, String rawResponse) throws Exception {
        if (rawResponse == null || rawResponse.isBlank()) {
            return List.of();
        }

        JsonNode root = objectMapper.readTree(rawResponse);
        JsonNode textNode = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (textNode.isMissingNode() || textNode.isNull()) {
            return List.of();
        }

        String jsonText = stripMarkdownFences(textNode.asText().trim());
        JsonNode findingsArray = objectMapper.readTree(jsonText);
        if (!findingsArray.isArray()) {
            return List.of();
        }

        List<ReviewFinding> results = new ArrayList<>();
        for (JsonNode item : findingsArray) {
            String message = item.path("message").asText("").trim();
            if (message.isEmpty()) {
                continue;
            }

            ReviewFinding finding = new ReviewFinding();
            finding.setSubmission(submission);
            finding.setSourceTool("AI");
            finding.setFileName(file.getFileName());
            finding.setLineNumber(Math.max(1, item.path("lineNumber").asInt(1)));
            finding.setSeverity(normalize(item.path("severity").asText("MEDIUM"), VALID_SEVERITIES, "MEDIUM"));
            finding.setCategory(normalize(item.path("category").asText("CODE_SMELL"), VALID_CATEGORIES, "CODE_SMELL"));
            finding.setMessage(message);
            finding.setSuggestion(item.path("suggestion").asText("Refactor and add unit tests.").trim());
            results.add(finding);
        }
        return results;
    }

    private ReviewFinding buildFallbackFinding(
            CodeSubmission submission,
            SourceFile file,
            String category,
            String severity,
            String message,
            String suggestion) {
        ReviewFinding finding = new ReviewFinding();
        finding.setSubmission(submission);
        finding.setSourceTool("AI");
        finding.setCategory(category);
        finding.setSeverity(severity);
        finding.setFileName(file.getFileName());
        finding.setLineNumber(1);
        finding.setMessage(message);
        finding.setSuggestion(suggestion);
        return finding;
    }

    private String normalize(String value, Set<String> allowed, String fallback) {
        String upper = value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
        return allowed.contains(upper) ? upper : fallback;
    }

    private String stripMarkdownFences(String text) {
        if (text.startsWith("```")) {
            int firstNewline = text.indexOf('\n');
            if (firstNewline > 0) {
                text = text.substring(firstNewline + 1);
            }
            if (text.endsWith("```")) {
                text = text.substring(0, text.length() - 3).trim();
            }
        }
        return text;
    }

    private String abbreviate(String message) {
        if (message == null || message.isBlank()) {
            return "LLM request error";
        }
        String singleLine = message.replaceAll("\\s+", " ").trim();
        return singleLine.length() > 120 ? singleLine.substring(0, 120) + "..." : singleLine;
    }
}