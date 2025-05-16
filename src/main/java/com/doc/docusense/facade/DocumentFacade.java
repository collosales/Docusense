package com.doc.docusense.facade;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;

@Component
public class DocumentFacade {

    private final DocumentService documentService;

    @Autowired
    public DocumentFacade(DocumentService documentService) {
        this.documentService = documentService;
    }

    public String saveFile(MultipartFile file) throws IOException {
        return documentService.save(file);
    }

    public DocumentMetadataResponse detectFile(String filePath) {
        return documentService.detect(filePath);
    }

    public Optional<DocumentMetadata> getById(long docuID){
        return documentService.getById(docuID);
    }
}
