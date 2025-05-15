import commons.DocumentMetadata;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentControllerTest {

    @Mock
    private DocumentService mockService;
    @InjectMocks
    private DocumentController control;

    private DocumentMetadata documentMetadata;
    private DocumentMetadata documentMetadata2;

    @BeforeEach
    void setup(){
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
    }

    @Test
    void getById() {
        when(mockService.post(Mockito.any())).thenReturn(documentMetadata);
        control.add(documentMetadata);
        when(mockService.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        assertEquals(ResponseEntity.ok(documentMetadata),control.getById(documentMetadata.getId()));
    }

    @Test
    void addDocument() {
        when(mockService.isValidDocument(documentMetadata)).thenReturn(true);
        when(mockService.post(Mockito.any())).thenReturn(documentMetadata);
        control.add(documentMetadata);
        Mockito.verify(mockService).post(documentMetadata);
    }

    @Test
    void update() {
        when(mockService.isValidDocument(documentMetadata)).thenReturn(true);
        when(mockService.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        when(mockService.update(documentMetadata.getId(), documentMetadata)).thenReturn(true);
        control.add(documentMetadata);
        control.update(documentMetadata.getId(), documentMetadata);
        Mockito.verify(mockService).update(documentMetadata.getId(), documentMetadata);
    }

    @Test
    void delete() {
        when(mockService.getById(documentMetadata.getId())).thenReturn(documentMetadata);
        when(mockService.delete(documentMetadata.getId())).thenReturn(true);
        control.add(documentMetadata);
        control.delete(documentMetadata.getId());
        Mockito.verify(mockService).delete(documentMetadata.getId());
    }

    @Test
    void getAll() {
        List<DocumentMetadata> testList = new ArrayList<>();
        testList.add(documentMetadata);
        testList.add(documentMetadata2);
        when(mockService.getAll()).thenReturn(testList);
        assertEquals(testList, control.getAll().getBody());
        Mockito.verify(mockService).getAll();
    }

    @AfterEach
    public void tearDown() {
        Mockito.reset(mockService);
    }
}