package com.doc.docusense.facade;

import static org.junit.jupiter.api.Assertions.*;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.dto.DocumentMetadataDTO;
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

//    @Test
//    void testFacadeDetectsFileType() {
//        String path = "uploads/sample.txt";
//        DocumentMetadataDTO response = new DocumentMetadataDTO();
//        DocumentMetadata metadata = new DocumentMetadata();
//        metadata.setFilename("sample.txt");
//        response.setDocumentMetadata(metadata);
//        response.setStatus("success");
//
//        when(fileTypeService.detect(path)).thenReturn(response);
//
//        DocumentMetadataDTO result = facade.detectFile(path);
//
//        assertEquals("sample.txt", result.getDocumentMetadata().getFilename());
//        assertEquals("success", result.getStatus());
//    }
}
