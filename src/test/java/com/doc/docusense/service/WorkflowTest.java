package com.doc.docusense.service;

import com.doc.docusense.commons.*;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.SignatureRepository;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.workflow.Workflow;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;


@ExtendWith(MockitoExtension.class)
class WorkflowTest {

    @Mock
    private SignatureRepository signatureRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private DocumentRepository docuRepo;
    private Workflow workflow;
    private DocumentMetadata metadata;
    private User u;

    @BeforeEach
    void setUp() {
        metadata = new DocumentMetadata("name", "txt", "txt", Long.valueOf(16534), "b/b/");
        workflow = new Workflow(userRepository,  docuRepo, signatureRepository);
        u = new User("r@r", null, null, null, null, Dept.TECHNICAL, null, "BBB");
    }

    @Test
    void createEmailWorkflow() {
        List<String> emails = new ArrayList<>();
        String e = "r@tr";
        emails.add(e);
        User u = new User();
        Mockito.when(userRepository.findByEmail(e)).thenReturn(Optional.of(u));
        workflow.createEmailWorkflow(emails, metadata);
        metadata.setStatus(Status.IN_REVIEW);
        Mockito.verify(signatureRepository).save(new Signature(metadata, u));
        Mockito.verify(docuRepo).save(Mockito.any());
    }

    @Test
    void createIdWorkflow() {
        List<Long> emails = new ArrayList<>();
        Long id = 777L;
        emails.add(id);
        Mockito.when(userRepository.getUserById(id)).thenReturn(Optional.of(u));
        workflow.createIdWorkflow(emails, metadata);
        metadata.setStatus(Status.IN_REVIEW);
        Mockito.verify(docuRepo).save(Mockito.any());
    }

    @Test
    void createDeptWorkflow() {
    }

    @Test
    void hasSigned() {
    }

    @Test
    void hasSignedDocuId() {
    }

    @Test
    void hasSignedDept() {
    }

    @Test
    void checkAndUpdateStatus() {
    }
}