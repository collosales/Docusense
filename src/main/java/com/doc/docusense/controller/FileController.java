package com.doc.docusense.controller;

import com.doc.docusense.dto.FileMetadataResponse;
import com.doc.docusense.facade.FileFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileFacade fileFacade;

    @Autowired
    public FileController(FileFacade fileFacade) {
        this.fileFacade = fileFacade;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            String savedPath = fileFacade.saveFile(file);
            return ResponseEntity.ok("Uploaded successfully: " + savedPath);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving file: " + e.getMessage());
        }
    }

//    @GetMapping("/detect")
//    public ResponseEntity<String> detectFileType(@RequestParam("filename") String filename) {
//        String fileType = fileFacade.detectFileType("uploads/" + filename);
//        return ResponseEntity.ok("Detected type: " + fileType);
//    }

    @GetMapping("/detect")
    public ResponseEntity<FileMetadataResponse> detectFileType(@RequestParam("filename") String filename) {
        FileMetadataResponse metadata = fileFacade.detectFile("uploads/" + filename);
        HttpStatus status = metadata.getStatus().startsWith("error") ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return new ResponseEntity<>(metadata, status);
    }

}

