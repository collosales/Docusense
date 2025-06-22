package com.doc.docusense.facade;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Component
public class DocumentFacade {

    @Autowired
    private final DocumentService documentService;

    @Autowired
    public DocumentFacade(DocumentService documentService) {
        this.documentService = documentService;
    }

    /**
     * Saves the uploaded file to create DocumentMetadata.
     * @param file the uploaded multipart file
     * @param uploader the user who uploaded the file
     * @return a DTO containing metadata from document
     */
    public DocumentMetadataDTO saveFile(MultipartFile file, User uploader) {
        return documentService.detect(file, uploader);
    }

    /**
     * Retrieves document metadata by its unique ID.
     * @param docuID the ID of the document
     * @return an Optional containing the DocumentMetadata if found
     */
    public Optional<DocumentMetadata> getById(long docuID){
        return documentService.getById(docuID);
    }

    /**
     * Deletes a document by its ID if it exists.
     * @param id the ID of the document to delete
     * @return true if the document was deleted
     */
    public boolean delete(long id) {
        if (documentService.getById(id).isEmpty()){
            return false;
        }
        return documentService.deleteById(id);
    }

    /**
     * Retrieves all documents.
     * @return list of all DocumentMetadata
     */
    public List<DocumentMetadata> getAll() {
        return documentService.getAll();
    }

    /**
     * Searches for documents whose filenames contain the given keyword.
     * @param keyword the keyword to search in filenames
     * @return list of DocumentMetadata matching the keyword
     */
    public List<DocumentMetadata> searchByFileNameKeyword(String keyword) {
        return documentService.findByFileNameKeyword(keyword);
    }

    /**
     * Retrieves documents uploaded by the user identified by email.
     * @param email the uploader's email address
     * @return list of DocumentMetadata uploaded by the user
     */
    public List<DocumentMetadata> getDocumentsByUser(String email) {
        return documentService.getDocumentsByUser(email);
    }

    /**
     * Retrieves documents filtered by file extension.
     * @param extension the file extension to filter by
     * @return list of DocumentMetadata with the specified extension
     */
    public List<DocumentMetadata> getDocumentsByExtension(String extension) {
        return documentService.getDocumentsByExtension(extension);
    }

    /**
     * Validates the provided DocumentMetadata for basic correctness.
     * @param documentMetaData the document metadata to validate
     * @return true if the document metadata is valid
     */
    public boolean isValidDocument(DocumentMetadata documentMetaData) {
        if (documentMetaData == null || documentMetaData.getId() < 0){
            return false;
        }
        String filename = documentMetaData.getFilename();
        String extension = documentMetaData.getExtension();
        return filename != null && !filename.isEmpty() &&
                extension != null && !extension.isEmpty();
    }

    /**
     * Updates the metadata of a document.
     * @param docu the DocumentMetadata object to update
     */
    public void updateMetadata(DocumentMetadata docu) {
        documentService.updateMetadata(docu);
    }

    /**
     * Retrieves documents uploaded by a specific user
     * @param uploader the user who uploaded the documents
     * @return list of DocumentMetadata uploaded
     */
    public List<DocumentMetadata> getDocumentsByUploader(User uploader) {
        return documentService.getDocumentsByUploader(uploader);
    }
}
