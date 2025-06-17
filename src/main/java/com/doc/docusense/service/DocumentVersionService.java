package com.doc.docusense.service;

import com.doc.docusense.commons.DiffType;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.DocumentVersion;
import com.doc.docusense.commons.DocumentVersionDiff;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.DocumentVersionDiffRepository;
import com.doc.docusense.repos.DocumentVersionRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentVersionService {

    @Autowired
    private DocumentVersionRepository versionRepository;

    @Autowired
    private DocumentVersionDiffRepository diffRepository;

    @Autowired
    private DocumentService documentService;

    /**
     * Creates a new version of an existing document
     *
     * @param documentId     ID of the original document
     * @param file           The new file to be uploaded as a new version
     * @param user           User creating the new version
     * @param versionComment Comment describing the changes
     * @return DocumentVersion object of the newly created version
     */
    @Transactional
    public DocumentVersion createNewVersion(Long documentId, MultipartFile file, User user, String versionComment)
        throws IOException {
        // Get original document
        Optional<DocumentMetadata> documentOpt = documentService.getById(documentId);
        if (documentOpt.isEmpty()) {
            throw new IllegalArgumentException("Document not found with ID: " + documentId);
        }

        DocumentMetadata document = documentOpt.get();

        // Calculate file checksum
        String checksum = calculateChecksum(file.getBytes());

        // Check if this exact file already exists as a version
        Optional<DocumentVersion> existingVersion = versionRepository.findByChecksum(checksum);
        if (existingVersion.isPresent() && existingVersion.get().getDocument().getId() == documentId) {
            throw new IllegalArgumentException(
                "This file is identical to version " + existingVersion.get().getVersionNumber());
        }

        // Get next version number
        Integer nextVersionNumber = getNextVersionNumber(document);

        // Save file to versioned path
        String versionedFilePath = saveVersionedFile(file, document, nextVersionNumber);

        // Mark previous current version as not current
        Optional<DocumentVersion> currentVersion = versionRepository.findByDocumentAndIsCurrentVersionTrue(document);
        if (currentVersion.isPresent()) {
            currentVersion.get().setIsCurrentVersion(false);
            versionRepository.save(currentVersion.get());
        }

        // Create new version record
        DocumentVersion newVersion = new DocumentVersion(
            document,
            nextVersionNumber,
            versionedFilePath,
            file.getSize(),
            user,
            versionComment
        );
        newVersion.setChecksum(checksum);
        newVersion.setMimeType(file.getContentType());
        newVersion.setOriginalFilename(file.getOriginalFilename());
        newVersion.setIsCurrentVersion(true);

        DocumentVersion savedVersion = versionRepository.save(newVersion);

        // Update main document to point to new version
        document.setPath(versionedFilePath);
        document.setSize(file.getSize());
        document.setMimeType(file.getContentType());
        document.setFilename(file.getOriginalFilename());
        documentService.updateMetadata(document);

        // Create diff if there's a previous version
        if (currentVersion.isPresent()) {
            createVersionDiff(currentVersion.get(), savedVersion);
        }

        return savedVersion;
    }

    /**
     * Get all versions of a document
     *
     * @param documentId ID of the document
     * @return List of DocumentVersion ordered by version number (newest first)
     */
    public List<DocumentVersion> getDocumentVersions(Long documentId) {
        Optional<DocumentMetadata> documentOpt = documentService.getById(documentId);
        if (documentOpt.isEmpty()) {
            throw new IllegalArgumentException("Document not found with ID: " + documentId);
        }

        return versionRepository.findByDocumentOrderByVersionNumberDesc(documentOpt.get());
    }

    /**
     * Get a specific version of a document
     *
     * @param documentId    ID of the document
     * @param versionNumber Version number to retrieve
     * @return DocumentVersion if found
     */
    public Optional<DocumentVersion> getSpecificVersion(Long documentId, Integer versionNumber) {
        Optional<DocumentMetadata> documentOpt = documentService.getById(documentId);
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        return versionRepository.findByDocumentAndVersionNumber(documentOpt.get(), versionNumber);
    }

    /**
     * Get the current version of a document
     *
     * @param documentId ID of the document
     * @return Current DocumentVersion
     */
    public Optional<DocumentVersion> getCurrentVersion(Long documentId) {
        Optional<DocumentMetadata> documentOpt = documentService.getById(documentId);
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        return versionRepository.findByDocumentAndIsCurrentVersionTrue(documentOpt.get());
    }

    /**
     * Compare two versions of a document and return the differences
     *
     * @param documentId  ID of the document
     * @param fromVersion Version number to compare from
     * @param toVersion   Version number to compare to
     * @return DocumentVersionDiff object containing the differences
     */
    public Optional<DocumentVersionDiff> compareVersions(Long documentId, Integer fromVersion, Integer toVersion) {
        Optional<DocumentMetadata> documentOpt = documentService.getById(documentId);
        if (documentOpt.isEmpty()) {
            return Optional.empty();
        }

        DocumentMetadata document = documentOpt.get();
        Optional<DocumentVersion> fromVersionOpt = versionRepository.findByDocumentAndVersionNumber(document, fromVersion);
        Optional<DocumentVersion> toVersionOpt = versionRepository.findByDocumentAndVersionNumber(document, toVersion);

        if (fromVersionOpt.isEmpty() || toVersionOpt.isEmpty()) {
            return Optional.empty();
        }

        return diffRepository.findByFromVersionAndToVersion(fromVersionOpt.get(), toVersionOpt.get());
    }

    /**
     * Revert document to a specific version
     *
     * @param documentId    ID of the document
     * @param versionNumber Version to revert to
     * @param user          User performing the revert
     * @param revertComment Comment for the revert action
     * @return New DocumentVersion created from the revert
     */
    @Transactional
    public DocumentVersion revertToVersion(Long documentId, Integer versionNumber, User user, String revertComment)
        throws IOException {
        Optional<DocumentVersion> targetVersionOpt = getSpecificVersion(documentId, versionNumber);
        if (targetVersionOpt.isEmpty()) {
            throw new IllegalArgumentException("Version " + versionNumber + " not found for document " + documentId);
        }

        DocumentVersion targetVersion = targetVersionOpt.get();

        // Read the file content from the target version
        Path targetPath = Paths.get(targetVersion.getFilePath());
        if (!Files.exists(targetPath)) {
            throw new IllegalArgumentException(
                "File for version " + versionNumber + " no longer exists at path: " + targetVersion.getFilePath());
        }

        byte[] fileContent = Files.readAllBytes(targetPath);

        // Create a new version with the reverted content
        String comment = revertComment != null ? revertComment : "Reverted to version " + versionNumber;

        // Create new version by copying the old file content
        DocumentMetadata document = targetVersion.getDocument();
        Integer nextVersionNumber = getNextVersionNumber(document);

        // Save reverted file content as new version
        String revertedFilePath =
            saveVersionContent(fileContent, document, nextVersionNumber, targetVersion.getOriginalFilename());

        // Mark current version as not current
        Optional<DocumentVersion> currentVersion = versionRepository.findByDocumentAndIsCurrentVersionTrue(document);
        if (currentVersion.isPresent()) {
            currentVersion.get().setIsCurrentVersion(false);
            versionRepository.save(currentVersion.get());
        }

        // Create new version record
        DocumentVersion revertedVersion = new DocumentVersion(
            document,
            nextVersionNumber,
            revertedFilePath,
            (long) fileContent.length,
            user,
            comment
        );
        revertedVersion.setChecksum(calculateChecksum(fileContent));
        revertedVersion.setMimeType(targetVersion.getMimeType());
        revertedVersion.setOriginalFilename(targetVersion.getOriginalFilename());
        revertedVersion.setIsCurrentVersion(true);

        DocumentVersion savedVersion = versionRepository.save(revertedVersion);

        // Update main document
        document.setPath(revertedFilePath);
        document.setSize((long) fileContent.length);
        document.setFilename(targetVersion.getOriginalFilename());
        documentService.updateMetadata(document);

        return savedVersion;
    }

    // ===== PRIVATE HELPER METHODS =====

    private Integer getNextVersionNumber(DocumentMetadata document) {
        Optional<Integer> maxVersion = versionRepository.findMaxVersionNumber(document);
        return maxVersion.orElse(0) + 1;
    }

    private String saveVersionedFile(MultipartFile file, DocumentMetadata document, Integer versionNumber)
        throws IOException {
        Path versionsDir = Paths.get("uploads", "versions", String.valueOf(document.getId()));
        Files.createDirectories(versionsDir);

        String filename = "v" + versionNumber + "_" + file.getOriginalFilename();
        Path filePath = versionsDir.resolve(filename);

        file.transferTo(filePath);
        return filePath.toString();
    }

    private String saveVersionContent(byte[] content, DocumentMetadata document, Integer versionNumber,
                                      String originalFilename) throws IOException {
        Path versionsDir = Paths.get("uploads", "versions", String.valueOf(document.getId()));
        Files.createDirectories(versionsDir);

        String filename = "v" + versionNumber + "_" + originalFilename;
        Path filePath = versionsDir.resolve(filename);

        Files.write(filePath, content);
        return filePath.toString();
    }

    private String calculateChecksum(byte[] content) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(content);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    private void createVersionDiff(DocumentVersion fromVersion, DocumentVersion toVersion) {
        // Basic diff creation - you can enhance this with actual file content comparison
        DocumentVersionDiff diff = new DocumentVersionDiff();
        diff.setFromVersion(fromVersion);
        diff.setToVersion(toVersion);

        // Determine diff type based on file sizes and types
        if (!fromVersion.getMimeType().equals(toVersion.getMimeType())) {
            diff.setDiffType(DiffType.MAJOR_REVISION);
        } else if (Math.abs(fromVersion.getFileSize() - toVersion.getFileSize()) > fromVersion.getFileSize() * 0.1) {
            diff.setDiffType(DiffType.CONTENT_CHANGE);
        } else {
            diff.setDiffType(DiffType.MINOR_REVISION);
        }

        // Create a basic summary
        long sizeDiff = toVersion.getFileSize() - fromVersion.getFileSize();
        String summary = String.format("Version %d to %d: Size change %+d bytes",
            fromVersion.getVersionNumber(), toVersion.getVersionNumber(), sizeDiff);
        diff.setChangesSummary(summary);

        diffRepository.save(diff);
    }
}