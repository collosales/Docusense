package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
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
        DocumentMetadata documentMetadata = new DocumentMetadata();
        if (!Files.exists(path)) {
            response.setStatus("error: file not found");
            return response;
        }

        try {
            documentMetadata.setFilename(path.getFileName().toString());
            documentMetadata.setSize(Files.size(path));
            documentMetadata.setPath(filePath);

            String mime = Files.probeContentType(path);
            documentMetadata.setMimeType(mime != null ? mime : "unknown");

            // Get extension
            String filename = path.getFileName().toString();
            int dotIndex = filename.lastIndexOf(".");
            documentMetadata.setExtension(dotIndex != -1 ? filename.substring(dotIndex + 1) : "none");
            response.setDocumentMetadata(documentMetadata);

            response.setStatus("success");
        } catch (IOException e) {
            response.setStatus("error: " + e.getMessage());
        }

        return response;
    }

}

