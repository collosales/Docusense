package com.docusense.ai_microservice.service;

import com.docusense.ai_microservice.Repo.DocumentDataRepository;
import com.docusense.ai_microservice.common.DocumentData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
public class DocumentDataService {

    @Value("${summary.output.directory}")
    private String summaryDirectory;

    @Autowired
    private final DocumentDataRepository docuRepo;

    @Autowired
    public DocumentDataService(DocumentDataRepository docuRepo) {
        this.docuRepo = docuRepo;
    }

    public DocumentData getDocuData(long Id) throws NoSuchElementException {
        return docuRepo.getDocumentDataByDocuId(Id).get();
    }

    public DocumentData makeDocuData(long Id, String path) throws NoSuchElementException {
        DocumentData data = new DocumentData(Id, path);
        return docuRepo.save(data);
    }

    public void update(DocumentData data) {
        docuRepo.save(data);
    }

    public DocumentData makeDocuDataWS(long id, String path, String summary, String name) {
        DocumentData data = new DocumentData(id, path);
        String summaryPath = null;
        try {
            summaryPath = saveSummaryToFile(name, summary);
        } catch (IOException e) {
            throw new RuntimeException("broke while making new docudata");
        }
        data.setSummary(summaryPath);
        return docuRepo.save(data);
    }

    public DocumentData makeDocuDataFull(long id, String path, String summary, String name, String type) {
        DocumentData data = new DocumentData(id, path);
        String summaryPath = null;
        try {
            summaryPath = saveSummaryToFile(name, summary);
        } catch (IOException e) {
            throw new RuntimeException("broke while making new docudata");
        }
        data.setSummary(summaryPath);
        data.setType(type);
        return docuRepo.save(data);
    }


    /**
     * Saves the summary to a text file in the summary folder
     * @param summary The summary content to save
     * @return The path to the saved summary file
     * @throws IOException if there's an error creating directories or writing the file
     *
    public String saveSummaryToFile(String name, String summary) throws IOException {
        // Create summary directory if it doesn't exist
        Path summaryDir = Paths.get(summaryDirectory);
        if (!Files.exists(summaryDir)) {
            Files.createDirectories(summaryDir);
            System.out.println("Created summary directory: " + summaryDir.toAbsolutePath());
        }
        // Generate summary file name based on original file name
        Path summaryFilePath = summaryDir.resolve(name);


        // Write summary to file
        Files.writeString(summaryFilePath, summary,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);

        String absolutePath = summaryFilePath.toAbsolutePath().toString();
        System.out.println("Summary saved to: " + absolutePath);

        return absolutePath;
    }*/

    /**
     * Saves the summary to a text file in the summary folder
     * @param name The base name for the summary file
     * @param summary The summary content to save
     * @return The path to the saved summary file
     * @throws IOException if there's an error creating directories or writing the file
     */
    public String saveSummaryToFile(String name, String summary) throws IOException {
        // Create summary directory if it doesn't exist
        Path summaryDir = Paths.get(summaryDirectory);
        if (!Files.exists(summaryDir)) {
            Files.createDirectories(summaryDir);
            System.out.println("Created summary directory: " + summaryDir.toAbsolutePath());
        }

        // Generate unique filename to avoid overwriting
        String uniqueFileName = generateUniqueFileName(summaryDir, name);
        Path summaryFilePath = summaryDir.resolve(uniqueFileName);

        // Write summary to file
        Files.writeString(summaryFilePath, summary,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING);

        String absolutePath = summaryFilePath.toAbsolutePath().toString();
        System.out.println("Summary saved to: " + absolutePath);

        return absolutePath;
    }

    /**
     * Generates a unique filename to prevent overwriting existing files
     * @param directory The directory where the file will be saved
     * @param baseName The base name for the file
     * @return A unique filename
     */
    private String generateUniqueFileName(Path directory, String baseName) {
        // Remove extension if present
        String nameWithoutExtension;
        String extension = ".txt";

        if (baseName.contains(".")) {
            int lastDotIndex = baseName.lastIndexOf('.');
            nameWithoutExtension = baseName.substring(0, lastDotIndex);
            // Keep original extension if it's not .txt
            String originalExtension = baseName.substring(lastDotIndex);
            if (!originalExtension.equals(".txt")) {
                extension = "_summary.txt";
            } else {
                extension = ".txt";
            }
        } else {
            nameWithoutExtension = baseName;
        }

        // Create base filename with timestamp
        String baseFileName = nameWithoutExtension + "_summary_" + extension;
        Path proposedPath = directory.resolve(baseFileName);

        // If file still exists (unlikely but possible), add a counter
        int counter = 1;
        while (Files.exists(proposedPath)) {
            String counterFileName = nameWithoutExtension + "_summary_" + counter + extension;
            proposedPath = directory.resolve(counterFileName);
            counter++;
        }

        return proposedPath.getFileName().toString();
    }

    /**
     * reads a file by string
     * @param path path
     * @return file dump
     * @throws IOException if file not found
     */
    public String readFile(String path) throws IOException {
        Path filePath = Paths.get(path);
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

    public List<String> pathParser(String input){
        String regex = "\\\\";
        List<String> collect = Arrays.stream(input.split(regex)).map(String::valueOf)
                .collect(Collectors.toList());
        System.out.println(collect);
        return collect;
    }
}
