package com.doc.docusense.util;

import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
public class DocumentDetector {

    /**
     * Probes and returns the MIME type of file given its file path.
     * @param filePath the path to the file whose type is to be determined.
     * @return The MIME type of the file, "unknown" (if it cannot be determined), or an error message.
     */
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

