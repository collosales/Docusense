package com.doc.docusense.util;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class DocumentDetector {

    public String probeMimeType(String filePath) {
        Path path = Paths.get(filePath);
        if (!Files.exists(path)) return "error: file not found";

        try {
            String mime = Files.probeContentType(path);
            return mime != null ? mime : "unknown";
        } catch (IOException e) {
            return "error: " + e.getMessage();
        }
    }
}

