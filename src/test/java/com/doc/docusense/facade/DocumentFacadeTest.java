package com.doc.docusense.facade;

import static org.junit.jupiter.api.Assertions.*;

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
        response.setDocumentname("sample.txt");
        response.setStatus("success");

        when(fileTypeService.detect(path)).thenReturn(response);

        DocumentMetadataResponse result = facade.detectFile(path);

        assertEquals("sample.txt", result.getDocumentname());
        assertEquals("success", result.getStatus());
    }
}
