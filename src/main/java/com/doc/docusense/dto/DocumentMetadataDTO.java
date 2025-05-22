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

    public DocumentMetadataDTO(){}

    public DocumentMetadataDTO(DocumentMetadata documentMetadata, String status) {
        this.documentMetadata = documentMetadata;
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentMetadataDTO that)) return false;
        return getDocumentMetadata().equals(that.getDocumentMetadata())
                && getStatus().equals(that.getStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDocumentMetadata(), getStatus());
    }

    @Override
    public String toString() {
        return "DocumentMetadataDTO{" +
                "documentMetadata=" + documentMetadata +
                ", status='" + status + '\'' +
                '}';
    }
//
//    public static DocumentMetadataDTO convertToDTO(DocumentMetadata documentMetadata, String status) {
//        DocumentMetadataDTO documentMetadataDTO = new DocumentMetadataDTO();
//        documentMetadataDTO.setDocumentMetadata(documentMetadata);
//        documentMetadataDTO.setStatus(status);
//        return documentMetadataDTO;
//    }
}
