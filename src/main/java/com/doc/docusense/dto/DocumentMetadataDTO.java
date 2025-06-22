package com.doc.docusense.dto;

import com.doc.docusense.commons.DocumentMetadata;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
public class DocumentMetadataDTO {
    private DocumentMetadata documentMetadata;
    private String status;

    // Empty constructor
    public DocumentMetadataDTO(){}

    // Constructor with documentmetadata and status
    public DocumentMetadataDTO(DocumentMetadata documentMetadata, String status) {
        this.documentMetadata = documentMetadata;
        this.status = status;
    }

    /**
     * equals method
     * @param o other object
     * @return true if dto is equal to the other
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentMetadataDTO that)) return false;
        return getDocumentMetadata().equals(that.getDocumentMetadata())
                && getStatus().equals(that.getStatus());
    }

    /**
     * hashcode method
     * @return hashcode as an integer number
     */
    @Override
    public int hashCode() {
        return Objects.hash(getDocumentMetadata(), getStatus());
    }

    /**
     * string method
     * @return string representation of dto
     */
    @Override
    public String toString() {
        return "DocumentMetadataDTO{" +
                "documentMetadata=" + documentMetadata +
                ", status='" + status + '\'' +
                '}';
    }
}
