package com.doc.docusense.facade;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.service.DocumentService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DocumentFacadeTest {

    @InjectMocks
    private DocumentFacade documentFacade;
    @Mock
    private DocumentService documentService;

    private DocumentMetadata documentMetadata;
    private DocumentMetadata documentMetadata2;
    private DocumentMetadataDTO documentMetadataDTO;
    private User user;

    @BeforeEach
    void setup(){
        user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        documentMetadata2 = new DocumentMetadata("DocuIntelligence.docx",
                "application/docx",
                "docx",
                204800,
                "/uploads/documents/DocuIntelligence.docx");
        documentMetadata.setUploader(user);
        documentMetadataDTO = new DocumentMetadataDTO(documentMetadata, "OK");
    }

    @Test
    void saveFile() throws Exception {
        MultipartFile file = mock(MultipartFile.class);
        String path = "DocuIntelligence.pdf";
        when(documentService.save(file)).thenReturn(path);
        when(documentService.detect(path, user)).thenReturn(documentMetadataDTO);

        assertEquals(documentMetadataDTO, documentFacade.saveFile(file, user));
        verify(documentService, times(1)).save(file);
        verify(documentService, times(1)).detect(path, user);
    }

    @Test
    void detectFile() {
        String path = "DocuIntelligence.pdf";
        when(documentService.detect(path, user)).thenReturn(documentMetadataDTO);
        assertEquals(documentMetadataDTO, documentFacade.detectFile(path, user));
        verify(documentService).detect(path, user);
    }

    @Test
    void getById() {
        when(documentService.getById(0)).thenReturn(Optional.of(documentMetadata));
        assertEquals(Optional.of(documentMetadata), documentFacade.getById(0));
        verify(documentService, times(1)).getById(0);
    }

    @Test
    void deleteFalse() {
        when(documentService.getById(0)).thenReturn(Optional.empty());
        assertFalse(documentFacade.delete(0));
        verify(documentService, times(1)).getById(0);
        verify(documentService, never()).deleteById(anyLong());
    }

    @Test
    void delete() {
        when(documentService.getById(0)).thenReturn(Optional.of(documentMetadata));
        when(documentService.deleteById(0)).thenReturn(true);
        assertTrue(documentFacade.delete(0));
        verify(documentService, times(1)).getById(0);
        verify(documentService, times(1)).deleteById(anyLong());
    }

    @Test
    void getAll() {
        List<DocumentMetadata> testList = List.of(documentMetadata, documentMetadata2);
        when(documentService.getAll()).thenReturn(testList);
        assertEquals(testList, documentFacade.getAll());
        verify(documentService, times(1)).getAll();
    }

    @Test
    void searchByFileNameKeyword() {
        String keyword = "DocuIntelligence.pdf";
        List<DocumentMetadata> testList = List.of(documentMetadata);
        when(documentService.findByFileNameKeyword(keyword)).thenReturn(testList);
        assertEquals(testList, documentFacade.searchByFileNameKeyword(keyword));
        verify(documentService, times(1)).findByFileNameKeyword(keyword);
    }

    @Test
    void getDocumentsByUser() {
        String email = "harshm1624@gmail.com";
        List<DocumentMetadata> testList = List.of(documentMetadata);
        when(documentService.getDocumentsByUser(email)).thenReturn(testList);
        assertEquals(testList, documentFacade.getDocumentsByUser(email));
        verify(documentService).getDocumentsByUser(email);
    }

    @Test
    void getDocumentsByExtension() {
        String extension = "pdf";
        List<DocumentMetadata> testList = List.of(documentMetadata);
        when(documentService.getDocumentsByExtension(extension)).thenReturn(testList);
        assertEquals(testList, documentFacade.getDocumentsByExtension(extension));
        verify(documentService, times(1)).getDocumentsByExtension(extension);
    }

    @Test
    void updateMetadata() {
        doNothing().when(documentService).updateMetadata(documentMetadata);
        documentFacade.updateMetadata(documentMetadata);
        verify(documentService, times(1)).updateMetadata(documentMetadata);
    }

    @Test
    void testIsValidDocument() {
        assertFalse(documentFacade.isValidDocument(null));
        documentMetadata.setId(-1); // Assuming there's a setter for ID
        assertFalse(documentFacade.isValidDocument(documentMetadata));

        documentMetadata.setId(1);
        documentMetadata.setFilename(null);
        assertFalse(documentFacade.isValidDocument(documentMetadata));

        documentMetadata.setFilename("");
        assertFalse(documentFacade.isValidDocument(documentMetadata));

        documentMetadata.setFilename("DocuIntelligence.pdf");
        documentMetadata.setExtension(null);
        assertFalse(documentFacade.isValidDocument(documentMetadata));

        documentMetadata.setExtension("");
        assertFalse(documentFacade.isValidDocument(documentMetadata));

        documentMetadata.setExtension("pdf");
        assertTrue(documentFacade.isValidDocument(documentMetadata));
    }

    @Test
    public void getDocumentsByUploader() {
        when(documentService.getDocumentsByUploader(user)).thenReturn(List.of(documentMetadata));
        assertTrue(documentFacade.getDocumentsByUploader(user).contains(documentMetadata));
        assertFalse(documentFacade.getDocumentsByUploader(user).contains(documentMetadata2));
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(documentService);
    }
}

