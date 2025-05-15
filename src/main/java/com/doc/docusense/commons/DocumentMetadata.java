package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "DOCUMENT")
@Getter
@Setter
@Data

@DiscriminatorValue("DOCUMENT")
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;
    @CreationTimestamp
    private LocalDateTime createdAt;
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    @Column(name = "filename")
    private String filename;
    @Column(name = "mimeType")
    private String mimeType;
    @Column(name = "extention")
    private String extension;
    @Column(name = "size")
    private long size;
    @Column(name = "path")
    private String path;
    @Column(name = "status")
    private Status status;


    @Column(name = "status")
    private Status status;

    public DocumentMetadata(){}

    public DocumentMetadata(String filename, String mimeType, String extension,
                            long size, String path) {
        this.filename = filename;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.path = path;
        this.status = Status.UPLOADED;

    }

    /* commented these out since lombok generates them automatically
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

*///    @Override
//    public boolean equals(Object o) {
//        if (this == o) return true;
//        if (!(o instanceof DocumentMetadata that)) return false;
//        return getSize() == that.getSize()
//                && getCreatedAt().equals(that.getCreatedAt())
//                && getUpdatedAt().equals(that.getUpdatedAt())
//                && getId() == that.getId()
//                && getFilename().equals(that.getFilename())
//                && getMimeType().equals(that.getMimeType())
//                && getExtension().equals(that.getExtension())
//                && getPath().equals(that.getPath());
//    }
//
//    @Override
//    public int hashCode() {
//        return Objects.hash(getId(), getCreatedAt(), getUpdatedAt(), getFilename(), getMimeType(), getExtension(), getSize(), getPath());
//    }
*/
    @Override
    public String toString() {
        return "The Metadata of the file is given by the " +
                "id: " + id + '\'' +
                ", filename: '" + filename + '\'' +
                ", mimeType: '" + mimeType + '\'' +
                ", extension: '" + extension + '\'' +
                ", size: " + size +
                "and path: '" + path + '\'';
    }
}

