package com.doc.docusense.dto;

import java.util.Objects;

public class DocumentMetadataResponse {
    private String documentname;
    private String mimeType;
    private String extension;
    private long size;
    private String path;
    private String status;

    public DocumentMetadataResponse(){}

    public DocumentMetadataResponse(String documentname, String mimeType, String extension,
                                    long size, String path, String status) {
        this.documentname = documentname;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.path = path;
        this.status = status;
    }

    public String getDocumentname() {
        return documentname;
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

    public void setDocumentname(String documentname) {
        this.documentname = documentname;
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
        if (!(o instanceof DocumentMetadataResponse that)) return false;
        return getSize() == that.getSize()
                && getDocumentname().equals(that.getDocumentname())
                && getMimeType().equals(that.getMimeType())
                && getExtension().equals(that.getExtension())
                && getPath().equals(that.getPath())
                && getStatus().equals(that.getStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDocumentname(), getMimeType(), getExtension(), getSize(), getPath(), getStatus());
    }
}
