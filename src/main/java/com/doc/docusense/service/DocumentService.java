package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.DocumentVersion;
import com.doc.docusense.commons.Status;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.DocumentVersionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

import static com.doc.docusense.service.DocumentVersionService.calculateChecksum;

@Service
public class DocumentService {

    @Autowired
    private final DocumentRepository docuRepo;

    @Autowired
    private final DocumentVersionRepository versionRepository;

    @Autowired
    public DocumentService(DocumentRepository docuRepo, DocumentVersionRepository versionRepository) {
        this.docuRepo = docuRepo;
        this.versionRepository = versionRepository;
    }

//    /** deprecated
//     * Saves a file to the local filesystem.
//     * @param file the file to be saved
//     * @return file path to be saved in the metadata database
//     * @throws IOException
//     */
//    public String save(MultipartFile file, DocumentMetadataDTO documentMetadataDTO) throws IOException {
//        Path dir = Paths.get("uploads", String.valueOf(documentMetadataDTO.getDocumentMetadata().getId()));
//        Files.createDirectories(dir);
//        Path path = dir.resolve(file.getOriginalFilename());
//        file.transferTo(path);
//        System.out.println(path);
//        return path.toString();
//    }

    /**
     * Detects metadata of a document and saves to document, version db.
     * <p>
     * This method checks if the file exists, retrieves its details (such as name, size, path, MIME type),
     * stores this metadata in the database, and returns a response DTO with the associated results.
     *
     * @param file the document file
     * @param uploader the uploader of the document file, used to set the uploader ID in the metadata entity
     * @return DocumentMetadataDTO containing the document's metadata and status of the detection
     */
    public DocumentMetadataDTO detect(MultipartFile file, User uploader) {
        DocumentMetadataDTO response = new DocumentMetadataDTO();
        DocumentMetadata documentMetadata = new DocumentMetadata();

        try {
            // First, save the document metadata to get the database ID
            documentMetadata.setFilename(file.getOriginalFilename());
            documentMetadata.setSize(file.getSize());
            documentMetadata.setUploader(uploader);

            // Get file extension
            String filename = file.getOriginalFilename();
            int dotIndex = filename.lastIndexOf(".");
            documentMetadata.setExtension(dotIndex != -1 ? filename.substring(dotIndex + 1) : "none");

            // Detect MIME type from the original file
            String mime = file.getContentType();
            documentMetadata.setMimeType(mime != null ? mime : "unknown");

            documentMetadata.setStatus(
                    documentMetadata.getStatus() != null && !documentMetadata.getStatus().equals(Status.UPLOADED) ?
                            documentMetadata.getStatus() : Status.UPLOADED);

            // Save to get the database ID
            DocumentMetadata savedMetadata = docuRepo.save(documentMetadata);
            Long documentId = savedMetadata.getId();

            // Create directory structure using the database ID
            Path dir = Paths.get("uploads", String.valueOf(documentId));
            Files.createDirectories(dir);
            Path absolutePath = dir.resolve(file.getOriginalFilename());

            // Transfer the file to the new location
            file.transferTo(absolutePath);

            // Check if the file was successfully saved
            if (!Files.exists(absolutePath)) {
                response.setStatus("error: file could not be saved");
                return response;
            }

            // Update metadata with the relative path (for storage in database)
            String relativePath = Paths.get("uploads", String.valueOf(documentId), file.getOriginalFilename()).toString();
            savedMetadata.setPath(relativePath);

            // Update the file size from the actual saved file
            savedMetadata.setSize(Files.size(absolutePath));

            // Save the updated metadata
            docuRepo.save(savedMetadata);

            // Create document version with the relative path
            DocumentVersion newVersion = new DocumentVersion(
                    savedMetadata,
                    1,
                    relativePath,  // Use relative path here too
                    savedMetadata.getSize(),
                    uploader,
                    null
            );
            newVersion.setChecksum(calculateChecksum(Files.readAllBytes(absolutePath)));
            newVersion.setMimeType(savedMetadata.getMimeType());
            newVersion.setOriginalFilename(savedMetadata.getFilename());
            newVersion.setIsCurrentVersion(true);

            versionRepository.save(newVersion);

            response.setDocumentMetadata(savedMetadata);
            response.setStatus("success");

        } catch (IOException e) {
            e.printStackTrace();
            response.setStatus("error: " + e.getMessage());
        } catch (Exception e) {
            response.setStatus("error: database operation failed - " + e.getMessage());
        }

        return response;
    }

    /**
     * Detects metadata of a document from its file path.
     * @param filePath the path to the document file
     * @return metadata of the document if found
     * @throws NoSuchFileException file not found
     */
    public DocumentMetadata getByPath(String filePath) throws NoSuchFileException {
        // Create "path" object & initialize the response DTO and the metadata entity
        Path path = Paths.get(filePath);
        Optional<DocumentMetadata> documentMetadata;

        // Check if the file exists on the path
        if (!Files.exists(path)) {
            throw new NoSuchFileException(filePath);
        }


        // Get the metadata from the file details
        documentMetadata = docuRepo.getDocumentMetadataByPath(filePath);
        if (documentMetadata.isEmpty()) {
            throw new NoSuchFileException(filePath);
        }
        return documentMetadata.get();
    }

    public Optional<DocumentMetadata> getById(long docuID) {
        return docuRepo.getDocumentMetadataById(docuID);
    }

    public boolean deleteById(long id) {
        if (!docuRepo.existsById(id)) {
            return false;
        }
        docuRepo.deleteById(id);
        return true;
    }

    public void updateMetadata(DocumentMetadata docu) {
        docuRepo.save(docu);
    }

    public List<DocumentMetadata> getAll() {
        return docuRepo.findAll();
    }

    public List<DocumentMetadata> findByFileNameKeyword(String keyword) {
        return docuRepo.findByFilenameContains(keyword);
    }

    public List<DocumentMetadata> getDocumentsByUser(String email) {
        return docuRepo.findDocumentsByUserEmail(email);
    }

    public List<DocumentMetadata> getDocumentsByExtension(String extension) {
        return docuRepo.findDocumentMetadataByExtensionContaining(extension);
    }

    public List<DocumentMetadata> getDocumentsByUploader(User uploader) {
        return docuRepo.findDocumentMetadataByUploaderId(uploader.getId());
    }

}

