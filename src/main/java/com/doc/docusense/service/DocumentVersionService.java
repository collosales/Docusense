package com.doc.docusense.service;

import com.doc.docusense.commons.*;
import com.doc.docusense.repos.DocumentVersionDiffRepository;
import com.doc.docusense.repos.DocumentVersionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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
        String versionedFilePath = saveVersionedFile(file, document, nextVersionNumber - 1);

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

        // Create diff with the previous version if it exists
        currentVersion.ifPresent(documentVersion -> createAndSaveVersionDiff(documentVersion, savedVersion));

        return savedVersion;
    }

    /**
     * Get all versions of a document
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
     * This method now supports comparison between ANY two versions, not just consecutive ones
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

        DocumentVersion fromVer = fromVersionOpt.get();
        DocumentVersion toVer = toVersionOpt.get();

        // Check if we already have this comparison saved
        Optional<DocumentVersionDiff> existingDiff = diffRepository.findByFromVersionAndToVersion(fromVer, toVer);
        if (existingDiff.isPresent()) {
            return existingDiff;
        }

        // Create the comparison on-demand
        try {
            DocumentVersionDiff diff = createVersionDiff(fromVer, toVer);
            return Optional.of(diffRepository.save(diff));
        } catch (IOException e) {
            System.err.println("Error creating diff between versions " + fromVersion + " and " + toVersion + ": " + e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Revert document to a specific version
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

        // Create diff between the previous current version and this revert
        currentVersion.ifPresent(documentVersion -> createAndSaveVersionDiff(documentVersion, savedVersion));

        return savedVersion;
    }

    // ===== PRIVATE HELPER METHODS =====

    /**
     * get the next version number of document
     */
    private Integer getNextVersionNumber(DocumentMetadata document) {
        Optional<Integer> maxVersion = versionRepository.findMaxVersionNumber(document);
        return maxVersion.orElse(0) + 1;
    }

    /**
     * save the new version of this document with the version number.
     */
    private String saveVersionedFile(MultipartFile file, DocumentMetadata document, Integer versionNumber)
        throws IOException {
        Path versionsDir = Paths.get("uploads",  String.valueOf(document.getId()));
        Files.createDirectories(versionsDir);
        String versionedFilename;
        if (versionNumber == 0) {
            versionedFilename = file.getOriginalFilename().replaceAll("\\..*$", "") +
                    (!document.getExtension().equals("none") ? "." + document.getExtension() : "");
        } else {
            versionedFilename = file.getOriginalFilename().replaceAll("\\..*$", "") + " (" + versionNumber + ")" +
                    (!document.getExtension().equals("none") ? "." + document.getExtension() : "");
        }

        Path filePath = versionsDir.resolve(versionedFilename);

        file.transferTo(filePath);
        return filePath.toString();
    }

    /**
     * save the given content as a versioned file for the specified document.
     */
    private String saveVersionContent(byte[] content, DocumentMetadata document, Integer versionNumber,
                                      String originalFilename) throws IOException {
        Path versionsDir = Paths.get("uploads", String.valueOf(document.getId()));
        Files.createDirectories(versionsDir);

        String versionedFilename;
        if (versionNumber == 0) {
            versionedFilename = originalFilename.replaceAll("\\..*$", "") +
                    (!document.getExtension().equals("none") ? "." + document.getExtension() : "");
        } else {
            versionedFilename = originalFilename.replaceAll("\\..*$", "") + " (" + versionNumber + ")" +
                    (!document.getExtension().equals("none") ? "." + document.getExtension() : "");
        }
        Path filePath = versionsDir.resolve(versionedFilename);

        Files.write(filePath, content);
        return filePath.toString();
    }

    /**
     * calculate the checksum of the content
     */
    public static String calculateChecksum(byte[] content) {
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

    /**
     * Creates and saves a version diff - used for consecutive versions
     */
    private void createAndSaveVersionDiff(DocumentVersion fromVersion, DocumentVersion toVersion) {
        try {
            DocumentVersionDiff diff = createVersionDiff(fromVersion, toVersion);
            diffRepository.save(diff);
        } catch (IOException e) {
            System.err.println("Error creating diff between versions " +
                fromVersion.getVersionNumber() + " and " + toVersion.getVersionNumber() + ": " + e.getMessage());
        }
    }

    /**
     * Creates a detailed version diff with actual line change tracking
     * This method now properly calculates line additions, deletions, and modifications
     */
    public DocumentVersionDiff createVersionDiff(DocumentVersion fromVersion, DocumentVersion toVersion) throws IOException {
        DocumentVersionDiff diff = new DocumentVersionDiff();
        diff.setFromVersion(fromVersion);
        diff.setToVersion(toVersion);

        // Check if files exist
        Path fromPath = Paths.get(fromVersion.getFilePath());
        Path toPath = Paths.get(toVersion.getFilePath());

        if (!Files.exists(fromPath) || !Files.exists(toPath)) {
            // Fallback to basic diff if files don't exist
            diff.setDiffType(DiffType.MAJOR_REVISION);
            diff.setChangesSummary("File comparison unavailable - files not found");
            diff.setLinesAdded(0);
            diff.setLinesRemoved(0);
            diff.setLinesModified(0);
            return diff;
        }

        try {
            // Read file contents
            String fromContent = Files.readString(fromPath);
            String toContent = Files.readString(toPath);

            // Calculate line differences
            LineComparisonResult comparison = compareLines(fromContent, toContent);

            // Set line change counts
            diff.setLinesAdded(comparison.linesAdded);
            diff.setLinesRemoved(comparison.linesRemoved);
            diff.setLinesModified(comparison.linesModified);

            // Determine diff type based on changes
            int totalChanges = comparison.linesAdded + comparison.linesRemoved + comparison.linesModified;
            int totalOriginalLines = comparison.originalLineCount;

            if (totalOriginalLines == 0) {
                diff.setDiffType(DiffType.MAJOR_REVISION);
            } else {
                double changePercentage = (double) totalChanges / totalOriginalLines;
                if (changePercentage > 0.5) {
                    diff.setDiffType(DiffType.MAJOR_REVISION);
                } else if (changePercentage > 0.1) {
                    diff.setDiffType(DiffType.CONTENT_CHANGE);
                } else {
                    diff.setDiffType(DiffType.MINOR_REVISION);
                }
            }

            // Create summary
            String summary = String.format("Version %d → %d: +%d lines, -%d lines, ~%d modified lines",
                fromVersion.getVersionNumber(), toVersion.getVersionNumber(),
                comparison.linesAdded, comparison.linesRemoved, comparison.linesModified);
            diff.setChangesSummary(summary);

        } catch (Exception e) {
            // Fallback to basic comparison if content analysis fails
            diff.setDiffType(DiffType.CONTENT_CHANGE);
            long sizeDiff = toVersion.getFileSize() - fromVersion.getFileSize();
            String summary = String.format("Version %d → %d: Size change %+d bytes (Content analysis failed)",
                fromVersion.getVersionNumber(), toVersion.getVersionNumber(), sizeDiff);
            diff.setChangesSummary(summary);
            diff.setLinesAdded(0);
            diff.setLinesRemoved(0);
            diff.setLinesModified(0);
        }

        return diff;
    }

    /**
     * Compares two text contents line by line and returns detailed statistics
     */
    LineComparisonResult compareLines(String fromContent, String toContent) throws IOException {
        List<String> fromLines = readLines(fromContent);
        List<String> toLines = readLines(toContent);

        int linesAdded = 0;
        int linesRemoved = 0;
        int linesModified = 0;

        // Use a simple diff algorithm (Myers algorithm would be more sophisticated)
        int i = 0, j = 0;
        while (i < fromLines.size() || j < toLines.size()) {
            if (i >= fromLines.size()) {
                // Remaining lines in 'to' are added
                linesAdded += (toLines.size() - j);
                break;
            } else if (j >= toLines.size()) {
                // Remaining lines in 'from' are removed
                linesRemoved += (fromLines.size() - i);
                break;
            } else if (fromLines.get(i).equals(toLines.get(j))) {
                // Lines are identical, move both pointers
                i++;
                j++;
            } else {
                // Lines differ - try to determine if it's a modification, addition, or removal

                // Look ahead to see if this line appears later
                boolean foundInTo = false;
                boolean foundInFrom = false;

                // Check if the 'from' line appears later in 'to'
                for (int k = j + 1; k < Math.min(j + 5, toLines.size()); k++) {
                    if (fromLines.get(i).equals(toLines.get(k))) {
                        foundInTo = true;
                        break;
                    }
                }

                // Check if the 'to' line appears later in 'from'
                for (int k = i + 1; k < Math.min(i + 5, fromLines.size()); k++) {
                    if (toLines.get(j).equals(fromLines.get(k))) {
                        foundInFrom = true;
                        break;
                    }
                }

                if (foundInTo && !foundInFrom) {
                    // Line was added
                    linesAdded++;
                    j++;
                } else if (!foundInTo && foundInFrom) {
                    // Line was removed
                    linesRemoved++;
                    i++;
                } else {
                    // Line was modified (or complex change)
                    linesModified++;
                    i++;
                    j++;
                }
            }
        }

        return new LineComparisonResult(fromLines.size(), linesAdded, linesRemoved, linesModified);
    }

    /**
     * Reads content into lines, handling different line endings
     */
    List<String> readLines(String content) throws IOException {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new StringReader(content))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }

    /**
     * Result class for line comparison
     */
    public static class LineComparisonResult {
        final int originalLineCount;
        final int linesAdded;
        final int linesRemoved;
        final int linesModified;

        LineComparisonResult(int originalLineCount, int linesAdded, int linesRemoved, int linesModified) {
            this.originalLineCount = originalLineCount;
            this.linesAdded = linesAdded;
            this.linesRemoved = linesRemoved;
            this.linesModified = linesModified;
        }
    }
}