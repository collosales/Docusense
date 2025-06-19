package com.doc.docusense.facade;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class DocumentFacade {

    @Autowired
    private final DocumentService documentService;

    @Autowired
    public DocumentFacade(DocumentService documentService, DocumentRepository documentRepository) {
        this.documentService = documentService;
    }

    public DocumentMetadataDTO saveFile(MultipartFile file, User uploader) throws IOException, Exception {
//        DocumentMetadataDTO response = documentService.detect(file, uploader);
//        String filePath = documentService.save(file, response);
        return documentService.detect(file, uploader);
    }


//    public DocumentMetadataDTO detectFile(String filePath, User uploader) {
//        return documentService.detect(filePath, uploader);
//    }

    public Optional<DocumentMetadata> getById(long docuID){
        return documentService.getById(docuID);
    }

    public boolean delete(long id) {
        if (documentService.getById(id).isEmpty()){
            return false;
        }
        return documentService.deleteById(id);
    }

    public List<DocumentMetadata> getAll() {
        return documentService.getAll();
    }

    public List<DocumentMetadata> searchByFileNameKeyword(String keyword) {
        return documentService.findByFileNameKeyword(keyword);
    }


    public List<DocumentMetadata> getDocumentsByUser(String email) {
        return documentService.getDocumentsByUser(email);
    }

    public List<DocumentMetadata> getDocumentsByExtension(String extension) {
        return documentService.getDocumentsByExtension(extension);
    }

    public boolean isValidDocument(DocumentMetadata documentMetaData) {
        if (documentMetaData == null || documentMetaData.getId() < 0){
            return false;
        }
        String filename = documentMetaData.getFilename();
        String extension = documentMetaData.getExtension();
        return filename != null && !filename.isEmpty() &&
                extension != null && !extension.isEmpty();
    }

    public void updateMetadata(DocumentMetadata docu) {
        documentService.updateMetadata(docu);
    }

    public List<DocumentMetadata> getDocumentsByUploader(User uploader) {
        return documentService.getDocumentsByUploader(uploader);
    }
}
