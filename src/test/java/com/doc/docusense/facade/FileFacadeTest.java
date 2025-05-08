package com.doc.docusense.facade;

import static org.junit.jupiter.api.Assertions.*;

import com.doc.docusense.dto.FileMetadataResponse;
import com.doc.docusense.service.FileService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.mockito.Mockito.when;
//import static org.junit.jupiter.api.Assertions.*;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileFacadeTest {

    @InjectMocks
    private FileFacade facade;

    @Mock
    private FileService fileTypeService;

    @Test
    void testFacadeDetectsFileType() {
        String path = "uploads/sample.txt";
        FileMetadataResponse response = new FileMetadataResponse();
        response.setFilename("sample.txt");
        response.setStatus("success");

        when(fileTypeService.detect(path)).thenReturn(response);

        FileMetadataResponse result = facade.detectFile(path);

        assertEquals("sample.txt", result.getFilename());
        assertEquals("success", result.getStatus());
    }
}
