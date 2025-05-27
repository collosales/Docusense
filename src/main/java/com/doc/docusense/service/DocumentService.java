package com.doc.docusense.service;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.util.DocumentDetector;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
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

    public String save(MultipartFile file) throws IOException {
        Path dir = Paths.get("uploads");
        Files.createDirectories(dir);
        Path path = dir.resolve(file.getOriginalFilename());
        file.transferTo(path);
        return path.toString();
    }

//    public String detect(String filePath) {
//        return detector.probeMimeType(filePath);
//    }

    public DocumentMetadataDTO detect(String filePath) {
        Path path = Paths.get(filePath);
        DocumentMetadataDTO response = new DocumentMetadataDTO();
        DocumentMetadata documentMetadata = new DocumentMetadata();
        if (!Files.exists(path)) {
            response.setStatus("error: file not found");
            return response;
        }

        try {
            documentMetadata.setFilename(path.getFileName().toString());
            documentMetadata.setSize(Files.size(path));
            documentMetadata.setPath(filePath);

            String mime = Files.probeContentType(path);
            documentMetadata.setMimeType(mime != null ? mime : "unknown");

            // Get extension
            String filename = path.getFileName().toString();
            int dotIndex = filename.lastIndexOf(".");
            //documentMetadata.setExtension(dotIndex != -1 ? filename.substring(dotIndex + 1) : "none");
            response.setDocumentMetadata(documentMetadata);
            docuRepo.save(documentMetadata);
            response.setStatus("success");
        } catch (IOException e) {
            response.setStatus("error: " + e.getMessage());
        }

        return response;
    }

    public Optional<DocumentMetadata> getById(long docuID){
        return docuRepo.getDocumentMetadataById(docuID);
    }

    public boolean deleteById(long id) {
        if (!docuRepo.existsById(id)){
            return false;
        }
        return docuRepo.deleteById(id);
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

    public List<DocumentMetadata> getDocumentsByExtension(String extension){
        return docuRepo.findDocumentMetadataByExtensionContaining(extension);
    }

}

