package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "DOCUMENT")
@DiscriminatorValue("DOCUMENT")
@Getter
@Setter
@Data
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    @Column(name = "filename", nullable = false)
    private String filename;

    @Column(name = "mimeType")
    private String mimeType;

    @Column(name = "extention") // Consider fixing typo to "extension" if possible in DB too
    private String extension;

    @Column(name = "size")
    private long size;

    @Column(name = "path")
    private String path;

    @Column(name = "status")
    private Status status;

    public DocumentMetadata() {}

    public DocumentMetadata(String filename, String mimeType, String extension,
                            long size, String path) {
        this.filename = filename;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.path = path;
        this.status = Status.UPLOADED;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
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