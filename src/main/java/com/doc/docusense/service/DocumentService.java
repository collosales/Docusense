package com.doc.docusense.service;

import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.util.DocumentDetector;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class DocumentService {

    private final DocumentDetector detector;

    @Autowired
    public DocumentService(DocumentDetector detector) {
        this.detector = detector;
    }

    public String save(MultipartFile file) throws IOException {
        Path dir = Paths.get("uploads");
        Files.createDirectories(dir);
        Path path = dir.resolve(file.getOriginalFilename());
        file.transferTo(path);
        return path.toString();
    }

//    public String detect(String filePath) {
//        return detector.probeMimeType(filePath);
//    }

    public DocumentMetadataResponse detect(String filePath) {
        Path path = Paths.get(filePath);
        DocumentMetadataResponse response = new DocumentMetadataResponse();

        if (!Files.exists(path)) {
            response.setStatus("error: file not found");
            return response;
        }

        try {
            response.setDocumentname(path.getFileName().toString());
            response.setSize(Files.size(path));
            response.setPath(filePath);

            String mime = Files.probeContentType(path);
            response.setMimeType(mime != null ? mime : "unknown");

            // Get extension
            String filename = path.getFileName().toString();
            int dotIndex = filename.lastIndexOf(".");
            response.setExtension(dotIndex != -1 ? filename.substring(dotIndex + 1) : "none");

            response.setStatus("success");
        } catch (IOException e) {
            response.setStatus("error: " + e.getMessage());
        }

        return response;
    }

}

