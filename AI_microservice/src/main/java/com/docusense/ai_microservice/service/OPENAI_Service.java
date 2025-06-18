package com.docusense.ai_microservice.service;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.file.File;
import com.theokanning.openai.service.OpenAiService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Arrays;

@Service
public class OPENAI_Service {

    @Value("${spring.ai.openai.api-key}")
    private String apiKey;

    private OpenAiService openAiService;

    private OpenAiService getOpenAiService() {
        if (openAiService == null) {
            openAiService = new OpenAiService(apiKey, Duration.ofSeconds(60));
        }
        return openAiService;
    }

    /**
     * Summarizes a document using OpenAI API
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

            // Read the file content
            String fileName = filePath.getFileName().toString().toLowerCase();
            if(fileName.endsWith(".pdf") || fileName.endsWith(".doc") || fileName.endsWith(".docx"))
                return summarizeWithFileUpload(path);

            String fileContent = readFileContent(filePath);
            // Check file size (OpenAI has limits)
            if (fileContent.length() > 1000000) { // ~1MB limit for safety
                throw new RuntimeException("File is too large. Please use a smaller document.");
            }

            System.out.println(fileContent);
            // Create chat completion request with the document content
            ChatMessage systemMessage = new ChatMessage(
                    ChatMessageRole.SYSTEM.value(),
                    "You are a helpful assistant that creates accurate summaries of documents."
            );

            ChatMessage userMessage = new ChatMessage(
                    ChatMessageRole.USER.value(),
                    "Generate a summary for the following document:\n\n" + fileContent
            );

            ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                    .model("gpt-3.5-turbo") // or "gpt-4" if you have access
                    .messages(Arrays.asList(systemMessage, userMessage))
                    .maxTokens(1000) // Adjust based on desired summary length
                    .temperature(0.3) // Lower temperature for more focused summaries
                    .build();
            System.out.println("point 1");
            // Call OpenAI API
            ChatCompletionResult result = getOpenAiService().createChatCompletion(chatCompletionRequest);

            System.out.println(result.getObject());
            // Extract and return the summary
            if (result.getChoices() != null && !result.getChoices().isEmpty()) {
                return result.getChoices().get(0).getMessage().getContent().trim();
            } else {
                throw new RuntimeException("No response received from OpenAI API");
            }

        } catch (IOException e) {
            throw new RuntimeException("Error reading file: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Error calling OpenAI API: " + e.getMessage(), e);
        }
    }

    /**
     * Alternative method using OpenAI's file upload and assistant API
     * Note: This approach is more suitable for larger documents
     */
    public String summarizeWithFileUpload(String path) {
        try {
            Path filePath = Paths.get(path);

            // Check if file exists
            if (!Files.exists(filePath)) {
                throw new RuntimeException("File not found: " + path);
            }

            // Upload file to OpenAI
            File uploadedFile = getOpenAiService().uploadFile("assistants", filePath.toString());

            // Create a chat completion request referencing the uploaded file
            // Note: This is a simplified approach - in practice, you might want to use Assistants API
            String fileId = uploadedFile.getId();

            ChatMessage systemMessage = new ChatMessage(
                    ChatMessageRole.SYSTEM.value(),
                    "You are a helpful assistant that creates concise and accurate summaries of documents."
            );

            ChatMessage userMessage = new ChatMessage(
                    ChatMessageRole.USER.value(),
                    "Generate a summary for the uploaded document with file ID: " + fileId +
                            ". Please provide a comprehensive but concise summary."
            );

            ChatCompletionRequest chatCompletionRequest = ChatCompletionRequest.builder()
                    .model("gpt-3.5-turbo")
                    .messages(Arrays.asList(systemMessage, userMessage))
                    .maxTokens(1000)
                    .temperature(0.3)
                    .build();

            ChatCompletionResult result = getOpenAiService().createChatCompletion(chatCompletionRequest);

            // Clean up - delete the uploaded file
            try {
                getOpenAiService().deleteFile(fileId);
            } catch (Exception e) {
                // Log but don't fail the operation
                System.err.println("Warning: Could not delete uploaded file: " + e.getMessage());
            }

            if (result.getChoices() != null && !result.getChoices().isEmpty()) {
                return result.getChoices().get(0).getMessage().getContent().trim();
            } else {
                throw new RuntimeException("No response received from OpenAI API");
            }

        } catch (Exception e) {
            throw new RuntimeException("Error processing document with OpenAI: " + e.getMessage(), e);
        }
    }

    /**
     * Reads file content and handles different file types
     */
    private String readFileContent(Path filePath) throws IOException {
        String fileName = filePath.getFileName().toString().toLowerCase();

        if (fileName.endsWith(".txt") || fileName.endsWith(".md") ||
                fileName.endsWith(".csv") || fileName.endsWith(".json")) {
            // Read text files directly
            return Files.readString(filePath);
        } else if (fileName.endsWith(".pdf")) {
            // For PDF files, you might want to use a PDF library like Apache PDFBox
            throw new RuntimeException("PDF files require additional processing. Please convert to text first.");
        } else if (fileName.endsWith(".docx")) {
            // For Word documents, you might want to use Apache POI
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
}