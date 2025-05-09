package com.doc.docusense;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    private String filename;
    private String mimeType;
    private String extension;
    private long size;
    private String path;
    private String status;

    public DocumentMetadata(){}

    public DocumentMetadata(long id, LocalDateTime createdAt, LocalDateTime updatedAt, String filename, String mimeType, String extension,
                            long size, String path, String status) {
        this.id = id;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.filename = filename;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.path = path;
        this.status = status;
    }
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public String getFilename() {
        return filename;
    }

    public String getMimeType() {
        return mimeType;
    }

    public String getExtension() {
        return extension;
    }

    public long getSize() {
        return size;
    }

    public String getPath() {
        return path;
    }

    public String getStatus() {
        return status;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public void setExtension(String extension) {
        this.extension = extension;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentMetadata that)) return false;
        return getSize() == that.getSize()
                && getId() == that.getId()
                && getFilename().equals(that.getFilename())
                && getMimeType().equals(that.getMimeType())
                && getExtension().equals(that.getExtension())
                && getPath().equals(that.getPath())
                && getStatus().equals(that.getStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getFilename(), getMimeType(), getExtension(), getSize(), getPath(), getStatus());
    }

    @Override
    public String toString() {
        return "The Metadata of the file is given by the" +
                "id: " + id + '\'' +
                ", created at date: '" + createdAt.toString() + '\'' +
                ", updated at date: '" + updatedAt.toString() + '\'' +
                ", filename: '" + filename + '\'' +
                ", mimeType: '" + mimeType + '\'' +
                ", extension: '" + extension + '\'' +
                ", size: " + size +
                ", path: '" + path + '\'' +
                "and status: '" + status + '\'';
    }
}

