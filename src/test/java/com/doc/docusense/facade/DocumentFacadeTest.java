package com.doc.docusense.facade;

import static org.junit.jupiter.api.Assertions.*;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.DocumentService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.when;
//import static org.junit.jupiter.api.Assertions.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class DocumentFacadeTest {

    @InjectMocks
    private DocumentFacade facade;

    @Mock
    private DocumentService fileTypeService;

    @Test
    void testFacadeDetectsFileType() {
        String path = "uploads/sample.txt";
        DocumentMetadataResponse response = new DocumentMetadataResponse();
        DocumentMetadata metadata = new DocumentMetadata();
        metadata.setFilename("sample.txt");
        response.setDocumentMetadata(metadata);
        response.setStatus("success");

        when(fileTypeService.detect(path)).thenReturn(response);

        DocumentMetadataResponse result = facade.detectFile(path);

        assertEquals("sample.txt", result.getDocumentMetadata().getFilename());
        assertEquals("success", result.getStatus());
    }
}
