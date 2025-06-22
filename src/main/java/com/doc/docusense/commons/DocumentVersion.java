package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_versions")
@Getter
@Setter
@Data
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "document_id", nullable = false)
    private DocumentMetadata document;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "checksum")
    private String checksum; // SHA-256 hash for detecting identical files

    @ManyToOne
    @JoinColumn(name = "created_by", referencedColumnName = "id")
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "version_comment", length = 1000)
    private String versionComment;

    @Column(name = "is_current_version")
    private Boolean isCurrentVersion = false;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "original_filename")
    private String originalFilename;

    //Empty constructor
    public DocumentVersion() {}

    //Default constructor with document details
    public DocumentVersion(DocumentMetadata document, Integer versionNumber, String filePath,
                           Long fileSize, User createdBy, String versionComment) {
        this.document = document;
        this.versionNumber = versionNumber;
        this.filePath = filePath;
        this.fileSize = fileSize;
        this.createdBy = createdBy;
        this.versionComment = versionComment;
        this.isCurrentVersion = true;
    }
}
