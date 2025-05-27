package com.doc.docusense.facade;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.service.DocumentService;
import com.doc.docusense.repos.DocumentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Optional;

@Component
public class DocumentFacade {

    @Autowired
    private final DocumentService documentService;

    @Autowired
    private final DocumentRepository documentRepository;

    @Autowired
    public DocumentFacade(DocumentService documentService, DocumentRepository documentRepository) {
        this.documentService = documentService;

        this.documentRepository = documentRepository;
    }

    public DocumentMetadataDTO saveFile(MultipartFile file) throws IOException {

        return documentService.detect(documentService.save(file));
    }


    public DocumentMetadataDTO detectFile(String filePath) {
        return documentService.detect(filePath);
    }

    public Optional<DocumentMetadata> getById(long docuID){
        return documentService.getById(docuID);
    }
}
