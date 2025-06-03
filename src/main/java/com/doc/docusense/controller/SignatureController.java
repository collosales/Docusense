package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.workflow.Workflow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("/api/sign")
public class SignatureController {
    private final Workflow workflow;
    private final DocumentFacade documentFacade;
    private final UserService userService;

    @Autowired
    public SignatureController(Workflow workflow, DocumentFacade documentFacade, UserService userService) {
        this.workflow = workflow;
        this.documentFacade = documentFacade;
        this.userService = userService;
    }

    /**
     * Signs a document using a user id
     * @param docuId id of document to be signed
     * @param userId id of user signing
     * @return error code if request is not successful or 200 if request was successful
     * This will also try to sign the document using the user's department if
     * a signature with the id is not present
     */
    @PostMapping("/{docuId}")
    public ResponseEntity<String> signById(@PathVariable long docuId, @RequestParam("userId") Long userId) {
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        try{
            workflow.hasSignedDocuId(optionalUser.get().getEmail(), docuId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            if(signByDeptMethod(optionalUser.get().getDept(), docuId))
                return ResponseEntity.ok().build();
            return ResponseEntity.status(404).body("Signature not valid for this document");
        }
    }

    /**
     * Signs a document using a user id
     * @param docuId id of document to be signed
     * @param email email of user signing
     * @return error code if request is not successful or 200 if request was successful
     * This will also try to sign the document using the user's department if
     * a signature with the id is not present
     */
    @PostMapping("/{docuId}/email")
    public ResponseEntity<String> signByEmail(@PathVariable long docuId, @RequestParam("email") String email) {
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserByEmail(email);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        try{
            workflow.hasSignedDocuId(email, docuId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            if(signByDeptMethod(optionalUser.get().getDept(), docuId))
                return ResponseEntity.ok().build();
            return ResponseEntity.status(404).body("Signature not valid for this document");
        }
    }

    /**
     * Signs a document using a user's department
     * @param docuId id of document to be signed
     * @param userId id of user signing
     * @return error code if request is not successful or 200 if request was successful
     */
    @PostMapping("/{docuId}/dept")
    public ResponseEntity<String> signByDept(@PathVariable long docuId, @RequestParam("userId") Long userId) {
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty()) {
            System.out.println("lol");
            return ResponseEntity.status(404).body("File not found");
        }
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        if(signByDeptMethod(optionalUser.get().getDept(), docuId))
                return ResponseEntity.ok().build();
        return ResponseEntity.status(404).body("Signature not valid for this document");

    }

    private boolean signByDeptMethod(Dept dept, Long docuId){
        try{
            workflow.hasSignedDept(dept, docuId);
        } catch (NoSuchElementException e) {
            return false;
        }
        return true;
    }

    @PostMapping("/workflow/{docuId}/test/{userId}")
    public ResponseEntity<?> createWorkflowTest(@PathVariable long docuId, @PathVariable long userId) {
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if (optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserById(userId);
        if (optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");

        List<Long> ids = new ArrayList<>();
        ids.add(userId);
        try {
            workflow.createIdWorkflow(ids, optional.get());
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(406).body("User not found");
        }
        return ResponseEntity.ok().build();
    }
}
