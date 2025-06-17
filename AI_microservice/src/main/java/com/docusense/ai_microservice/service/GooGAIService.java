package com.docusense.ai_microservice.service;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

@Service
public class GooGAIService {

    @Value("${google.ai.api-key}")
    private String apiKey;

    @Value("${google.ai.base-url:https://generativelanguage.googleapis.com/v1beta}")
    private String baseUrl;

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    // Rate limiting configuration
    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_BACKOFF_MS = 2000; // 2 seconds for Google AI
    private static final int BACKOFF_MULTIPLIER = 2;
    public GooGAIService(RestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.objectMapper = objectMapper;
    }

    /**
     * Summarizes a document using Google AI Gemma 3 27B model
     *
     * @param path The file path to the document to be summarized
     * @return A string containing the summary of the document
     * @throws RuntimeException if there's an error reading the file or calling the API
     */
    public String summarize(String path) {
        try {
            Path filePath = Paths.get(path);

            // Check if file exists
            if (!Files.exists(filePath)) {
                throw new RuntimeException("File not found: " + path);
            }

            String fileName = filePath.getFileName().toString().toLowerCase();

            // For now, we'll handle text files directly. PDF/DOC processing would need additional libraries
            if (fileName.endsWith(".pdf") || fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
                throw new RuntimeException("PDF and Word document processing not implemented yet. Please convert to text first.");
            }

            String fileContent = readFileContent(filePath);

            // Check file size and truncate if necessary
            if (fileContent.length() > 200000) { // ~200KB limit for Google AI
                System.out.println("File is large, truncating content to avoid token limits");
                fileContent = fileContent.substring(0, 200000) + "\n\n[Content truncated due to size limits]";
            }

            System.out.println("Processing file content of length: " + fileContent.length());

            // Create the request for Google AI
            String prompt = "You are a helpful assistant that creates accurate and concise summaries of documents. " +
                    "Generate a comprehensive but concise summary for the following document:\n\n" + fileContent;

            return executeWithRetry(() -> callGoogleAI(prompt));

        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error calling Google AI API: " + e.getMessage(), e);
        }
    }

    /**
     * Classifies a document using Google AI Gemma 3 27B model
     *
     * @param path The file path to the document to be classified
     * @return A string containing the type of the document
     * @throws RuntimeException if there's an error reading the file or calling the API
     */
    public String classify(String path) {
        try {
            Path filePath = Paths.get(path);

            // Check if file exists
            if (!Files.exists(filePath)) {
                throw new RuntimeException("File not found: " + path);
            }

            String fileName = filePath.getFileName().toString().toLowerCase();

            // For now, we'll handle text files directly. PDF/DOC processing would need additional libraries
            if (fileName.endsWith(".pdf") || fileName.endsWith(".doc") || fileName.endsWith(".docx")) {
                throw new RuntimeException("PDF and Word document processing not implemented yet. Please convert to text first.");
            }
            String fileContent = readFileContent(filePath);

            // Check file size and truncate if necessary
            if (fileContent.length() > 200000) { // ~200KB limit for Google AI
                System.out.println("File is large, truncating content to avoid token limits");
                fileContent = fileContent.substring(0, 200000) + "\n\n[Content truncated due to size limits]";
            }

            System.out.println("Processing file content of length: " + fileContent.length());

            String types = "invoice, report, article, technical document or another type you find more fitting for this document";
            // Create the request for Google AI
            String prompt = "You are a helpful assistant that creates accurate and concise two word classification of documents. " +
                    "Classify the following document into one of these types:" + types + "\n\n" + fileContent;

            return executeWithRetry(() -> callGoogleAI(prompt));

        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error calling Google AI API: " + e.getMessage(), e);
        }
    }

    /**
     * Makes the actual call to Google AI API
     */
    private String callGoogleAI(String prompt) {
        try {
            if (apiKey == null || apiKey.trim().isEmpty()) {
                throw new RuntimeException("Google AI API key is not configured properly");
            }

            // Construct the URL with API key
            String url = baseUrl + "/models/gemma-3-27b-it:generateContent?key=" + apiKey;

            // Create request headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            // Create request body
            GoogleAIRequest request = new GoogleAIRequest();
            request.contents = List.of(new Content(List.of(new Part(prompt))));
            request.generationConfig = new GenerationConfig();
            request.generationConfig.maxOutputTokens = 500;
            request.generationConfig.temperature = 0.8;

            String requestBody = objectMapper.writeValueAsString(request);
            System.out.println("Making Google AI API call to: " + url);

            HttpEntity<String> entity = new HttpEntity<>(requestBody, headers);

            // Make the API call
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode() == HttpStatus.OK) {
                GoogleAIResponse aiResponse = objectMapper.readValue(response.getBody(), GoogleAIResponse.class);

                if (aiResponse.candidates != null && !aiResponse.candidates.isEmpty() &&
                        aiResponse.candidates.get(0).content != null &&
                        aiResponse.candidates.get(0).content.parts != null &&
                        !aiResponse.candidates.get(0).content.parts.isEmpty()) {

                    return aiResponse.candidates.get(0).content.parts.get(0).text.trim();
                } else {
                    throw new RuntimeException("No response content received from Google AI API");
                }
            } else {
                throw new RuntimeException("Google AI API returned status: " + response.getStatusCode());
            }

        } catch (HttpClientErrorException e) {
            if (e.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS) {
                throw new RateLimitException("Rate limit exceeded", e);
            }
            throw new RuntimeException("Google AI API error: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error calling Google AI API: " + e.getMessage(), e);
        }
    }

    /**
     * Generic retry mechanism with exponential backoff
     */
    private <T> T executeWithRetry(RetryableOperation<T> operation) throws Exception {
        Exception lastException = null;

        for (int attempt = 0; attempt < MAX_RETRIES; attempt++) {
            try {
                return operation.execute();
            } catch (Exception e) {
                lastException = e;

                // Check if it's a rate limiting error
                if (isRateLimitError(e)) {
                    long backoffTime = INITIAL_BACKOFF_MS * (long) Math.pow(BACKOFF_MULTIPLIER, attempt);
                    System.out.println("Rate limit hit. Attempt " + (attempt + 1) + "/" + MAX_RETRIES +
                            ". Waiting " + backoffTime + "ms before retry...");

                    if (attempt < MAX_RETRIES - 1) { // Don't sleep on the last attempt
                        try {
                            Thread.sleep(backoffTime);
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Interrupted during backoff", ie);
                        }
                    }
                } else {
                    // If it's not a rate limit error, don't retry
                    throw e;
                }
            }
        }

        throw new RuntimeException("Failed after " + MAX_RETRIES + " attempts", lastException);
    }

    /**
     * Check if the exception is due to rate limiting
     */
    private boolean isRateLimitError(Exception e) {
        if (e instanceof RateLimitException) {
            return true;
        }
        if (e instanceof HttpClientErrorException) {
            HttpClientErrorException httpException = (HttpClientErrorException) e;
            return httpException.getStatusCode() == HttpStatus.TOO_MANY_REQUESTS;
        }
        return e.getMessage() != null &&
                (e.getMessage().contains("429") ||
                        e.getMessage().toLowerCase().contains("rate limit") ||
                        e.getMessage().toLowerCase().contains("quota exceeded"));
    }

    /**
     * Reads file content and handles different file types
     */
    public String readFileContent(Path filePath) throws IOException {
        String fileName = filePath.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".txt") || fileName.endsWith(".md") ||
                fileName.endsWith(".csv") || fileName.endsWith(".json")) {
            return Files.readString(filePath);
        } else if (fileName.endsWith(".pdf")) {
            throw new RuntimeException("PDF files require additional processing. Please convert to text first.");
        } else if (fileName.endsWith(".docx")) {
            throw new RuntimeException("Word documents require additional processing. Please convert to text first.");
        } else {
            // Try to read as text file
            return Files.readString(filePath);
        }
    }

    /**
     * Utility method to validate file size before processing
     */
    private boolean isFileSizeValid(Path filePath) throws IOException {
        long fileSizeInBytes = Files.size(filePath);
        long maxSizeInBytes = 10 * 1024 * 1024; // 10MB limit
        return fileSizeInBytes <= maxSizeInBytes;
    }

    // DTOs for Google AI API
    public static class GoogleAIRequest {
        public List<Content> contents;
        public GenerationConfig generationConfig;
    }

    public static class Content {
        public List<Part> parts;

        public Content(List<Part> parts) {
            this.parts = parts;
        }
    }

    public static class Part {
        public String text;

        public Part(String text) {
            this.text = text;
        }
    }

    public static class GenerationConfig {
        public Integer maxOutputTokens;
        public Double temperature;
    }

    public static class GoogleAIResponse {
        public List<Candidate> candidates;
    }

    public static class Candidate {
        public Content content;
        @JsonProperty("finishReason")
        public String finishReason;
    }

    /**
     * Custom exception for rate limiting
     */
    public static class RateLimitException extends RuntimeException {
        public RateLimitException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Functional interface for retry operations
     */
    @FunctionalInterface
    private interface RetryableOperation<T> {
        T execute() throws Exception;
    }

}