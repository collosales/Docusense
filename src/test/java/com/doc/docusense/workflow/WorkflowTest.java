package com.doc.docusense.workflow;

import com.doc.docusense.commons.*;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.SignatureRepository;
import com.doc.docusense.repos.StatusRepository;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.service.NotificationService;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class WorkflowTest {

    @Mock
    private SignatureRepository signatureRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DocumentRepository docuRepo;
    @Mock
    private StatusRepository statusRepository;
    @Mock
    private NotificationService notificationService;

    private Workflow workflow;
    private DocumentMetadata documentMetadata;
    private User user;

    @BeforeEach
    void setUp() {
        user = new User("harshm1624@gmail.com", "Harsh", "Mishra", "+123456789", "Amsterdam", Dept.FINANCIAL, "CEO", "hashpassword@123");
        user.setId(1L);
        documentMetadata = new DocumentMetadata("DocuIntelligence.pdf",
                "application/pdf",
                "pdf",
                102400,
                "/uploads/documents/DocuIntelligence.pdf");
        documentMetadata.setId(1L);
        workflow = new Workflow(userRepository,  docuRepo, signatureRepository, statusRepository, notificationService);
    }

    @Test
    void createEmailWorkflow() {
        List<String> emails = new ArrayList<>();
        String e = "harshm1624@gmail.com";
        emails.add(e);
        User u = new User();
        when(userRepository.findByEmail(e)).thenReturn(Optional.of(u));
        workflow.createEmailWorkflow(emails, documentMetadata);
        documentMetadata.setStatus(Status.IN_REVIEW);
        verify(signatureRepository).save(new Signature(documentMetadata, u));
        verify(docuRepo).save(Mockito.any());
    }

    @Test
    void createIdWorkflow() {
        List<Long> emails = new ArrayList<>();
        long id = 1L;
        emails.add(id);
        when(userRepository.getUserById(id)).thenReturn(Optional.of(user));
        workflow.createIdWorkflow(emails, documentMetadata);
        documentMetadata.setStatus(Status.IN_REVIEW);
        verify(signatureRepository).save(new Signature(documentMetadata, user));
        verify(signatureRepository).save(Mockito.any());
    }

    @Test
    void createDeptWorkflow() {
        List<Dept> depts = new ArrayList<>();
        Dept dept = Dept.FINANCIAL;
        depts.add(dept);
        workflow.createDeptWorkflow(depts, documentMetadata);
        documentMetadata.setStatus(Status.IN_REVIEW);
        verify(docuRepo).save(Mockito.any());
        verify(signatureRepository).save(new Signature(documentMetadata, dept));
    }

    @Test
    void hasSigned() {
        Signature signature = new Signature(documentMetadata, user);
        signature.setSigned(false);

        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.of(signature));
        when(userRepository.findByEmail(user.getEmail()))
                .thenReturn(Optional.of(user));

        assertTrue(workflow.hasSigned(user.getEmail(), documentMetadata));
        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
        verify(userRepository).findByEmail(user.getEmail());
        verify(notificationService).createNotification(any(Notification.class));
    }

    @Test
    void hasSignedDocuId() {
        Signature signature = new Signature(documentMetadata, user);
        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.of(signature));
        assertTrue(workflow.hasSignedDocuId(user.getEmail(), documentMetadata.getId()));
        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
    }

    @Test
    void hasSignedDept() {
        Dept dept = Dept.FINANCIAL;
        Signature signature = new Signature(documentMetadata, dept);
        when(signatureRepository.getSignatureByDeptAndDocument_Id(dept, documentMetadata.getId()))
                .thenReturn(Optional.of(signature));
        assertTrue(workflow.hasSignedDept(dept, documentMetadata.getId()));
        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
    }

    @Test
    void checkAndUpdateStatusNoSignatures() {
        when(signatureRepository.getSignaturesByDocument_Id(documentMetadata.getId()))
                .thenReturn(new ArrayList<>());
        Status status = workflow.checkAndUpdateStatus(documentMetadata);
        assertEquals(Status.UPLOADED, status);
        verify(signatureRepository).getSignaturesByDocument_Id(documentMetadata.getId());
    }

    @Test
    void checkAndUpdateStatus() {
        Signature signature1 = new Signature(documentMetadata, user);
        signature1.setSigned(true);
        Signature signature2 = new Signature(documentMetadata, user);
        signature2.setSigned(true);
        ArrayList<Signature> signatures = new ArrayList<Signature>();
        signatures.add(signature1);
        signatures.add(signature2);
        when(signatureRepository.getSignaturesByDocument_Id(documentMetadata.getId()))
                .thenReturn(signatures);
        Status status = workflow.checkAndUpdateStatus(documentMetadata);
        assertEquals(Status.COMPLETED, status);
        verify(signatureRepository).getSignaturesByDocument_Id(documentMetadata.getId());
    }
    @Test
    void checkAndUpdateStatuss() {
        Signature signature1 = new Signature(documentMetadata, user);
        signature1.setSigned(true);
        Signature signature2 = new Signature(documentMetadata, user);
        signature2.setSigned(false);
        ArrayList<Signature> signatures = new ArrayList<Signature>();
        signatures.add(signature1);
        signatures.add(signature2);
        when(signatureRepository.getSignaturesByDocument_Id(documentMetadata.getId()))
                .thenReturn(signatures);
        Status status = workflow.checkAndUpdateStatus(documentMetadata);
        assertEquals(Status.IN_REVIEW, status);
        verify(signatureRepository).getSignaturesByDocument_Id(documentMetadata.getId());
    }

    @Test
    void checkAndUpdateCustomStatusNoSignatures() {
        Custom_Status cs = new Custom_Status(documentMetadata, "DocuIntelligence", 1L);
        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), documentMetadata.getStatus_index()))
                .thenReturn(Optional.of(cs));
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), cs.getIndex()))
                .thenReturn(Collections.emptyList());
        assertEquals("UPLOADED", workflow.checkAndUpdateCustomStatus(documentMetadata));
        assertEquals(Status.UPLOADED, documentMetadata.getStatus());
        verify(docuRepo).save(documentMetadata);
    }

    @Test
    void checkAndUpdateCustomStatusSignaturesUnsigned() {
        Custom_Status cs = new Custom_Status(documentMetadata, "DocuIntelligence", 1L);
        Signature s1 = new Signature(documentMetadata, user); s1.setSigned(true);
        Signature s2 = new Signature(documentMetadata, user); s2.setSigned(false);
        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), documentMetadata.getStatus_index()))
                .thenReturn(Optional.of(cs));
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), cs.getIndex()))
                .thenReturn(List.of(s1, s2));
        assertEquals("DocuIntelligence", workflow.checkAndUpdateCustomStatus(documentMetadata));
        assertEquals(Status.IN_REVIEW, documentMetadata.getStatus());
        verify(docuRepo).save(documentMetadata);
    }

    @Test
    void checkAndUpdateCustomStatusAllSigned() {
        documentMetadata.setStatus_index(1);
        documentMetadata.setMax_index(1);
        Custom_Status cs = new Custom_Status(documentMetadata, "DocuIntelligence", 1L);
        Signature s1 = new Signature(documentMetadata, user); s1.setSigned(true);
        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), 1))
                .thenReturn(Optional.of(cs));
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), 1))
                .thenReturn(List.of(s1));
        String result = workflow.checkAndUpdateCustomStatus(documentMetadata);
        assertEquals("COMPLETED", result);
        assertEquals(Status.COMPLETED, documentMetadata.getStatus());
        verify(docuRepo, times(2)).save(documentMetadata);
    }

    @Test
    void checkAndUpdateCustomStatus() {
        documentMetadata.setStatus_index(0);
        documentMetadata.setMax_index(2);
        Custom_Status currentStatus = new Custom_Status(documentMetadata, "DocuIntelligence", 0L);
        Custom_Status nextStatus = new Custom_Status(documentMetadata, "DocuIntelligencee", 1L);
        Signature signedSignature = new Signature(documentMetadata, user); signedSignature.setSigned(true);

        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), 0))
                .thenReturn(Optional.of(currentStatus));
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), 0))
                .thenReturn(List.of(signedSignature));
        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), 1))
                .thenReturn(Optional.of(nextStatus));
        Signature nextStageSignature = new Signature(documentMetadata, user);
        nextStageSignature.setEnabled(false);
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), 1))
                .thenReturn(List.of(nextStageSignature));

        assertEquals("DocuIntelligencee", workflow.checkAndUpdateCustomStatus(documentMetadata));
        assertEquals(1, documentMetadata.getStatus_index());
        verify(docuRepo, times(2)).save(documentMetadata);
        assertTrue(nextStageSignature.isEnabled());
        verify(signatureRepository).save(nextStageSignature);
    }

    @Test
    void signAny() {
        Signature signature = new Signature(documentMetadata, user);
        signature.setEnabled(true);
        ArrayList<Signature> signatures = new ArrayList<>();
        signatures.add(signature);
        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.of(signature));
        when(signatureRepository.getSignaturesByDocument_Id(documentMetadata.getId())).thenReturn(signatures);

        String result = workflow.signAny(documentMetadata, user);

        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
        assertEquals("email; status : COMPLETED", result);
    }

    @Test
    void signAnyCustomStatus() {
        documentMetadata.setCustom_workflow(true);
        Signature signature = new Signature(documentMetadata, user);
        signature.setEnabled(true);
        ArrayList<Signature> signatures = new ArrayList<>();
        signatures.add(signature);
        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.of(signature));
        Custom_Status cs = new Custom_Status(documentMetadata, "DocuIntelligence", 1L);
        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), documentMetadata.getStatus_index())).thenReturn(Optional.of(cs));
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), cs.getIndex())).thenReturn(signatures);

        String result = workflow.signAny(documentMetadata, user);

        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
        assertEquals("email; status : COMPLETED", result);
    }

    @Test
    void signAnyNotSigning() {
        Signature signature = new Signature(documentMetadata, user);
        signature.setEnabled(false);
        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.of(signature));
        assertEquals("Not signing yet.", workflow.signAny(documentMetadata, user));
        verify(signatureRepository, never()).save(any());
    }

    @Test
    void signAnyInStatus() {
        Signature signature = new Signature(documentMetadata, user.getDept());
        signature.setEnabled(true);
        ArrayList<Signature> signatures = new ArrayList<>();
        signatures.add(signature);

        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.empty());
        when(signatureRepository.findAllByDocumentIdAndDept(documentMetadata.getId(), user.getDept()))
                .thenReturn(Optional.of(signature));
        when(signatureRepository.getSignaturesByDocument_Id(documentMetadata.getId())).thenReturn(signatures);

        String result = workflow.signAny(documentMetadata, user);

        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
        assertEquals("dept; status : COMPLETED", result);
    }

    @Test
    void signAnyInStatusCustom() {
        documentMetadata.setCustom_workflow(true);
        Signature signature = new Signature(documentMetadata, user.getDept());
        signature.setEnabled(true);
        ArrayList<Signature> signatures = new ArrayList<>();
        signatures.add(signature);

        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.empty());
        when(signatureRepository.findAllByDocumentIdAndDept(documentMetadata.getId(), user.getDept()))
                .thenReturn(Optional.of(signature));
        Custom_Status cs = new Custom_Status(documentMetadata, "DocuIntelligence", 1L);
        when(statusRepository.findCustom_StatusByDocument_IdAndIndex(documentMetadata.getId(), documentMetadata.getStatus_index())).thenReturn(Optional.of(cs));
        when(signatureRepository.findAllByDocumentIdAndIndex(documentMetadata.getId(), cs.getIndex())).thenReturn(signatures);

        String result = workflow.signAny(documentMetadata, user);

        assertTrue(signature.isSigned());
        verify(signatureRepository).save(signature);
        assertEquals("dept; status : COMPLETED", result);
    }

    @Test
    void signAnyNotSigningTarget() {
        Signature signature = new Signature(documentMetadata, user.getDept());
        signature.setEnabled(false);
        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.empty());
        when(signatureRepository.findAllByDocumentIdAndDept(documentMetadata.getId(), user.getDept()))
                .thenReturn(Optional.of(signature));
        assertEquals("Not signing yet.", workflow.signAny(documentMetadata, user));
        verify(signatureRepository, never()).save(any());
    }

    @Test
    void signAny_shouldReturnSignatureNotFoundWhenNoneExists() {
        when(signatureRepository.getSignatureByDocument_IdAndPersonsEmail(documentMetadata.getId(), user.getEmail()))
                .thenReturn(Optional.empty());
        when(signatureRepository.findAllByDocumentIdAndDept(documentMetadata.getId(), user.getDept()))
                .thenReturn(Optional.empty());
        assertEquals("Signature not found", workflow.signAny(documentMetadata, user));
    }

    @Test
    void countByDocument() {
        Custom_Status cs1 = new Custom_Status(documentMetadata, "DocuIntelligence", 0L);
        Custom_Status cs2 = new Custom_Status(documentMetadata, "DocuIntelligencee", 1L);
        Custom_Status cs3 = new Custom_Status(documentMetadata, "DocuIntelligence", 2L);
        List<Custom_Status> statuses = List.of(
                cs1, cs2, cs3
        );
        when(statusRepository.findAllByDocumentId(1L)).thenReturn(statuses);
        assertEquals(2, workflow.countByDocument(1L));
    }

    @Test
    void getAllMine() {
        Signature sig1 = new Signature(documentMetadata, user);
        Signature sig2 = new Signature(new DocumentMetadata(), Dept.FINANCIAL);
        when(userRepository.findByEmail("harshm1624@gmail.com")).thenReturn(Optional.of(user));
        when(signatureRepository.findAllByPersonsId(1L)).thenReturn(List.of(sig1));
        when(signatureRepository.findAllByDept(Dept.FINANCIAL)).thenReturn(List.of(sig2));
        List<DocumentMetadata> result = workflow.getAllMine("harshm1624@gmail.com");
        assertEquals(2, result.size());
        assertTrue(result.contains(documentMetadata));
    }

    @Test
    void getAllMine2() {
        Signature sig1 = new Signature(documentMetadata, user);
        Signature sig2 = new Signature(documentMetadata, Dept.FINANCIAL);
        when(userRepository.findByEmail("harshm1624@gmail.com")).thenReturn(Optional.of(user));
        when(signatureRepository.findAllByPersonsId(1L)).thenReturn(List.of(sig1));
        when(signatureRepository.findAllByDept(Dept.FINANCIAL)).thenReturn(List.of(sig2));
        List<DocumentMetadata> result = workflow.getAllMine("harshm1624@gmail.com");
        assertEquals(1, result.size());
        assertTrue(result.contains(documentMetadata));
    }

    @Test
    void makeSign() {
        when(signatureRepository.save(any())).thenReturn(new Signature(documentMetadata, user));
        assertTrue(workflow.makeSign(documentMetadata, user));
        verify(signatureRepository).save(any(Signature.class));
    }

    @Test
    void makeSignExc() {
        when(signatureRepository.save(any())).thenThrow(new RuntimeException("DB error"));
        assertFalse(workflow.makeSign(documentMetadata, user));
        verify(signatureRepository).save(any(Signature.class));
    }

    @Test
    void addCustomStatus() {
        documentMetadata.setStatus_index(0);
        documentMetadata.setCustom_workflow(false);

        List<String> emails = List.of("harshm1624@gmail.com", "user2@example.com");
        List<Dept> depts = List.of(Dept.FINANCIAL, Dept.LEGAL);

        User user2 = new User("user2@example.com", "User2", "Two", "+222", "City2", Dept.LEGAL, "Role2", "pass2");

        when(userRepository.findByEmail("harshm1624@gmail.com")).thenReturn(Optional.of(user));
        when(userRepository.findByEmail("user2@example.com")).thenReturn(Optional.of(user2));

        boolean result = workflow.addCustomStatus(documentMetadata, "Docu", emails, depts);

        assertTrue(result);
        assertTrue(documentMetadata.isCustom_workflow());
        assertEquals(Status.IN_REVIEW, documentMetadata.getStatus());
        assertEquals(1, documentMetadata.getStatus_index());


        verify(docuRepo).save(documentMetadata);
        verify(statusRepository).save(argThat(cs ->
                cs.getName().equals("Docu") &&
                        cs.getDocument().equals(documentMetadata) &&
                        cs.getIndex() == documentMetadata.getMax_index()
        ));

        verify(signatureRepository, times(2)).save(argThat(s ->
                s.isCustomStatus() &&
                        (s.getDept() == Dept.FINANCIAL || s.getDept() == Dept.LEGAL) &&
                        s.getIndex() == documentMetadata.getMax_index()
        ));
    }

    @Test
    void addCustomStatusNoEmails() {
        List<String> emails = new ArrayList<>();
        List<Dept> depts = List.of(Dept.LEGAL);
        boolean result = workflow.addCustomStatus(documentMetadata, "Documents", emails, depts);
        assertTrue(result);
        verify(statusRepository).save(any(Custom_Status.class));
        verify(signatureRepository).save(argThat(s -> s.getDept() == Dept.LEGAL));
    }

    @Test
    void addCustomStatusNoDepts() {
        List<String> emails = List.of(user.getEmail());
        List<Dept> depts = new ArrayList<>();
        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        boolean result = workflow.addCustomStatus(documentMetadata, "Documents", emails, depts);
        assertTrue(result);
        verify(statusRepository).save(any(Custom_Status.class));
        verify(signatureRepository).save(any(Signature.class));
    }

    @Test
    void reject() {
        documentMetadata.setCustom_workflow(true);

        Signature sig1 = new Signature(documentMetadata, user);
        sig1.setIndex(1);
        Signature sig2 = new Signature(documentMetadata, user);
        sig2.setIndex(2);
        sig1.setSigned(true);
        sig2.setSigned(true);
        when(signatureRepository.findAllByDocumentId(1L)).thenReturn(List.of(sig1, sig2));

        assertTrue(workflow.reject(documentMetadata));
        assertEquals(Status.REJECTED, documentMetadata.getStatus());
        assertEquals(1, documentMetadata.getStatus_index());
        assertFalse(sig1.isSigned());
        assertFalse(sig2.isSigned());
        assertTrue(sig1.isEnabled());
        assertFalse(sig2.isEnabled());

        verify(docuRepo).save(documentMetadata);
        verify(signatureRepository, times(2)).save(any(Signature.class));
    }

    @Test
    void rejectCustom() {
        documentMetadata.setCustom_workflow(false);

        Signature sig1 = new Signature(documentMetadata, user);
        Signature sig2 = new Signature(documentMetadata, user);
        when(signatureRepository.findAllByDocumentId(1L)).thenReturn(List.of(sig1, sig2));

        assertTrue(workflow.reject(documentMetadata));
        assertEquals(Status.REJECTED, documentMetadata.getStatus());
        assertFalse(sig1.isSigned());
        assertFalse(sig2.isSigned());

        verify(docuRepo).save(documentMetadata);
        verify(signatureRepository, times(2)).save(any(Signature.class));
    }

    @Test
    void reapprove() {
        assertTrue(workflow.reapprove(documentMetadata));
        assertEquals(Status.IN_REVIEW, documentMetadata.getStatus());
        verify(docuRepo).save(documentMetadata);
    }

    @Test
    void eStatusByDocAndName() {
        when(statusRepository.findAllByDocumentIdAndAndName(1L, "Review")).thenReturn(Collections.emptyList());
        assertTrue(workflow.eStatusByDocAndName(documentMetadata, "Review"));
    }

    @Test
    void eStatusByDocAndNameList() {
        Custom_Status cs = new Custom_Status(documentMetadata, "DocuIntelligence", 0L);
        when(statusRepository.findAllByDocumentIdAndAndName(1L, "Review")).thenReturn(List.of(cs));
        assertFalse(workflow.eStatusByDocAndName(documentMetadata, "Review"));
    }

}