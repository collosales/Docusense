package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Status;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.util.DocumentDetector;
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

@Service
public class DocumentService {

    private final DocumentDetector detector;
    @Autowired
    private final DocumentRepository docuRepo;

    @Autowired
    public DocumentService(DocumentDetector detector, DocumentRepository docuRepo) {
        this.detector = detector;
        this.docuRepo = docuRepo;
    }

    /**
     * Saves a file to the local filesystem.
     * @param file the file to be saved
     * @return file path to be saved in the metadata database
     * @throws IOException
     */
    public String save(MultipartFile file) throws IOException {
        Path dir = Paths.get("uploads");
        Files.createDirectories(dir);
        Path path = dir.resolve(file.getOriginalFilename());
        file.transferTo(path);
        System.out.println(path);
        return path.toString();
    }

//    public String detect(String filePath) {
//        return detector.probeMimeType(filePath);
//    }

    /**
     * Detects metadata of a document from its file path.
     * <p>
     * This method checks if the file exists, retrieves its details (name, size, path, MIME type),
     * stores this metadata in the database, and returns a response DTO with the results.
     *
     * @param filePath the path to the document file
     * @return DocumentMetadataDTO containing the document's metadata and status of the detection
     */
    public DocumentMetadataDTO detect(String filePath, User uploader) {
        // Create "path" object & initialize the response DTO and the metadata entity
        Path path = Paths.get(filePath);
        DocumentMetadataDTO response = new DocumentMetadataDTO();
        DocumentMetadata documentMetadata = new DocumentMetadata();

        // Check if the file exists on the path
        if (!Files.exists(path)) {
            response.setStatus("error: file not found");
            return response;
        }

        try {
            // Get the metadata from the file details
            documentMetadata.setFilename(path.getFileName().toString());
            documentMetadata.setSize(Files.size(path));
            documentMetadata.setPath(filePath);

            // Detect the file type (default = "unknown" if unavailable)
            String mime = Files.probeContentType(path);
            documentMetadata.setMimeType(mime != null ? mime : "unknown");
            documentMetadata.setStatus(
                    !documentMetadata.getStatus().equals(Status.UPLOADED)?
                            documentMetadata.getStatus():Status.UPLOADED);
            documentMetadata.setUploader(uploader);
            // Get file extension
            String filename = path.getFileName().toString();
            int dotIndex = filename.lastIndexOf(".");
            documentMetadata.setExtension(dotIndex != -1 ? filename.substring(dotIndex + 1) : "none");

            response.setDocumentMetadata(documentMetadata);
            docuRepo.save(documentMetadata);
            response.setStatus("success");

        } catch (IOException e) {
            response.setStatus("error: " + e.getMessage());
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

