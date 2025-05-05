package com.doc.docusense.service;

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

    public String detect(String filePath) {
        return detector.probeMimeType(filePath);
    }
}

