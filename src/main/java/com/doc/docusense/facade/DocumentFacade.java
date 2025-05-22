package com.doc.docusense.facade;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataDTO;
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
