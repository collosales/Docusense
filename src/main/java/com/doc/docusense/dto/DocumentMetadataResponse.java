package com.doc.docusense.dto;

import com.doc.docusense.commons.DocumentMetadata;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Setter
@Getter
public class DocumentMetadataResponse {
    private DocumentMetadata documentMetadata;
    private String status;

    public DocumentMetadataResponse(){}

    public DocumentMetadataResponse(DocumentMetadata documentMetadata, String status) {
        this.documentMetadata = documentMetadata;
        this.status = status;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DocumentMetadataResponse that)) return false;
        return getDocumentMetadata().equals(that.getDocumentMetadata())
                && getStatus().equals(that.getStatus());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDocumentMetadata(), getStatus());
    }
}
