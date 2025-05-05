package com.doc.docusense.service;

import com.doc.docusense.dto.FileMetadataResponse;
import com.doc.docusense.util.FileDetector;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class FileService {

    private final FileDetector detector;

    @Autowired
    public FileService(FileDetector detector) {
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

    public FileMetadataResponse detect(String filePath) {
        Path path = Paths.get(filePath);
        FileMetadataResponse response = new FileMetadataResponse();

        if (!Files.exists(path)) {
            response.setStatus("error: file not found");
            return response;
        }

        try {
            response.setFilename(path.getFileName().toString());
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

