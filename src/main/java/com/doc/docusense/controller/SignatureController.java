package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import com.doc.docusense.converters.RequestBodyParser;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import com.doc.docusense.workflow.Workflow;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static com.doc.docusense.commons.Status.REJECTED;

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
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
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

    // Modified endpoint using HttpServletRequest
    @PostMapping("/this")
    public ResponseEntity<String> signDocument(HttpServletRequest request) {
        // Extract parameters from the request
        String docuIdParam = request.getParameter("docuId");
        String userEmail = JwtTokenUtil.extractEmail(JwtTokenUtil.extractToken(request));

        // Validate and parse parameters
        if (docuIdParam == null) {
            return ResponseEntity.status(400).body("Missing required parameters: docuId");
        }
        if(userEmail == null || userEmail.equals(""))
            return ResponseEntity.status(401).body("Not logged in");

        long docuId;

        try {
            docuId = Long.parseLong(docuIdParam);
        } catch (NumberFormatException e) {
            return ResponseEntity.status(406).body("Invalid parameter format");
        }

        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");

        Optional<User> optionalUser = userService.getUserByEmail(userEmail);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(404).body("User not found");

        try{
            workflow.hasSignedDocuId(optionalUser.get().getEmail(), docuId);
            return ResponseEntity.ok().build();
        } catch (NoSuchElementException e) {
            if(signByDeptMethod(optionalUser.get().getDept(), docuId))
                return ResponseEntity.ok().build();
            return ResponseEntity.status(404).body("Signature not valid for this document");
        }
    }

    @PutMapping("/{docuId}/customWdocuId")
    public ResponseEntity<String> createEmailCustomWorkflow(@PathVariable long docuId, HttpServletRequest request) {
        // Extract the string parameter from the request
        String params = request.getParameter("params");
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);

        // File not found
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        // Validate that the parameter exists
        if (params == null || params.trim().isEmpty()) {
            return ResponseEntity.status(400).body("Missing required parameter: params");
        }

        try {
            // Convert the string using the static method
            List<String> emails = RequestBodyParser.convertCustomWorkflowByEmail(params);
            // Validate that emails were extracted
            if (emails == null || emails.isEmpty()) {
                return ResponseEntity.status(400).body("No valid emails found in parameters");
            }


            String title = emails.removeFirst();
            DocumentMetadata docu = optional.get();

            workflow.addCustomStatusEmails(docu, title, emails);

            docu.setMax_index(docu.getMax_index() + 1);
            documentFacade.updateMetadata(docu);
            return ResponseEntity.ok("Email workflow created successfully");

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error creating email workflow: " + e.getMessage());
        }
    }

    @PostMapping("/{docuId}/signcustomWdocuId")
    public ResponseEntity<String> signEmailCustomWorkflow(@PathVariable long docuId, HttpServletRequest request) {
        String params = request.getParameter("sign");
        String userEmail = JwtTokenUtil.extractEmail(JwtTokenUtil.extractToken(request));

        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        // Validate that the parameter exists
        if (params == null || params.trim().isEmpty()) {
            return ResponseEntity.status(400).body("Missing required parameter: params");
        }
        if(userEmail == null || userEmail.equals(""))
            return ResponseEntity.status(401).body("Not logged in");
        try {
            String sign = workflow.signCustomByEmail(docuId, userEmail);
        } catch (NoSuchElementException e){
            ResponseEntity.status(406).body("Signature not required yet.");
        }
        if(params.equals("false")) {
            optional.get().setStatus(REJECTED);
            documentFacade.updateMetadata(optional.get());
        }
        return ResponseEntity.status(209).body("Document successfully rejected");
    }


    @PutMapping("/workflow/{docuId}/test/{userId}")
    public ResponseEntity<?> createWorkflowTest(@PathVariable long docuId, @PathVariable long userId){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);

        // File not found
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");

        // User not found
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");

        // User is NOT an admin
        //if(!userService.validate(userId))
        //    return ResponseEntity.status(401).body("Not an admin");


        try{
            workflow.makeSign(optional.get(), optionalUser.get());
        } catch (NoSuchElementException e){
            return ResponseEntity.status(406).body("User not found");
        }
        return ResponseEntity.ok().body("make success");
    }

}
