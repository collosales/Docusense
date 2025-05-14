package com.doc.docusense.controller;

import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.facade.DocumentFacade;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentFacade documentFacade;

    @Autowired
    public DocumentController(DocumentFacade documentFacade) {
        this.documentFacade = documentFacade;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadDocument(@RequestParam("document") MultipartFile file) {
        try {
            String savedPath = documentFacade.saveFile(file);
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
    public ResponseEntity<DocumentMetadataResponse> detectDocumentType(@RequestParam("documentname") String documentname) {
        DocumentMetadataResponse metadata = documentFacade.detectFile("uploads/" + documentname);
        HttpStatus status = metadata.getStatus().startsWith("error") ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return new ResponseEntity<>(metadata, status);
    }

}

