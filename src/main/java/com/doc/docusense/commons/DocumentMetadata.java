package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "document") // Use lowercase table name
@Getter
@Setter
@Data
@DiscriminatorValue("DOCUMENT")
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @CreationTimestamp
    @Column(name = "created_at") // Explicitly map to snake_case
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at") // Explicitly map to snake_case
    private LocalDateTime updatedAt;

    @Column(name = "filename")
    private String filename;

    @Column(name = "mime_type")
    private String mimeType;

    @Column(name = "EXTENTION")
    private String extension;

    @Column(name = "size")
    private long size;

    @Column(name = "path")
    private String path;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status = Status.UPLOADED;

    @Column(name = "custom_workflow")
    private boolean custom_workflow = false;

    @Column(name = "status_index")
    private int status_index;

    @Column(name = "max_index")
    private int max_index;

    @ManyToOne
    @JoinColumn(name = "uploader", referencedColumnName = "id")
    private User uploader;

    public DocumentMetadata(){}

    public DocumentMetadata(String filename, String mimeType, String extension,
                            long size, String path) {
        this.filename = filename;
        this.mimeType = mimeType;
        this.extension = detectExtension(filename);
        this.size = size;
        this.path = path;
    }

    /**
     * Detect file extension (type).
     * @param filename the name of the file to be inspected
     * @return the file extension String
     */
    public static String detectExtension(String filename) {
        if (filename == null || filename.trim().isEmpty()) {
            return "";
        }

        // Remove any path separators and get just the filename
        String cleanFilename = filename.substring(filename.lastIndexOf('/') + 1);
        cleanFilename = cleanFilename.substring(cleanFilename.lastIndexOf('\\') + 1);

        // Find the last dot
        int lastDotIndex = cleanFilename.lastIndexOf('.');

        // If no dot found, or dot is at the beginning (hidden files), return empty string
        if (lastDotIndex == -1 || lastDotIndex == 0) {
            return "";
        }

        // Extract extension and convert to lowercase
        return cleanFilename.substring(lastDotIndex + 1).toLowerCase().trim();
    }

    @Override
    public String toString() {
        return "The Metadata of the file is given by the " +
            "id: " + id + '\'' +
            ", filename: '" + filename + '\'' +
            ", mimeType: '" + mimeType + '\'' +
            ", extension: '" + extension + '\'' +
            ", size: " + size +
            " and path: '" + path + '\'';
    }
}