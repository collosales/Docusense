package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Status;
import com.doc.docusense.commons.User;
import com.doc.docusense.converters.RequestBodyParser;
import com.doc.docusense.dto.DocumentMetadataResponse;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.UserService;
import com.doc.docusense.workflow.Workflow;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentFacade documentFacade;
    private final Workflow workflow;
    private final UserService userService;
    @Autowired
    public DocumentController(DocumentFacade documentFacade, Workflow workflow, UserService userService) {
        this.documentFacade = documentFacade;
        this.workflow = workflow;
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentMetadata> getByPath(@PathVariable String path){
        Optional<DocumentMetadata> documentMetadata = documentFacade.getById(id);
        if (!documentMetadata.isPresent()){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(documentMetadata.get());
    }


    @DeleteMapping(path = {"/{id}"})
    public ResponseEntity<DocumentMetadata> delete(@PathVariable long id) {
        Optional<DocumentMetadata> delete = documentFacade.getById(id);
        if (!delete.isPresent()){
            return ResponseEntity.notFound().build();
        }
        boolean isDeleted = documentFacade.delete(id);
        if (!isDeleted){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(delete.get());
    }

    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<DocumentMetadata>> getAll() {
        List<DocumentMetadata> documents = documentFacade.getAll();
        return ResponseEntity.ok(documents);
    }


    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<DocumentMetadata>> searchByKeyword(@RequestParam String keyword) {
        List<DocumentMetadata> results = documentFacade.searchByKeyword(keyword);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<List<DocumentMetadata>> getDocumentsByUser(@PathVariable String email) {
        List<DocumentMetadata> documents = documentFacade.getDocumentsByUser(email);
        return ResponseEntity.ok(documents);
        //might have to do some encoding with @ in email as it is a pathvariable
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadFile(@RequestParam("document") MultipartFile file) {
        try {
            String savedPath = documentFacade.saveFile(file);
            return ResponseEntity.ok("Uploaded successfully: " + savedPath);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving file: " + e.getMessage());
        }
    }

//    @GetMapping("/detect")
//    public ResponseEntity<String> detectFileType(@RequestParam("filename") String filename) {
//        String fileType = fileFacade.detectFileType("uploads/" + filename);
//        return ResponseEntity.ok("Detected type: " + fileType);
//    }

    @GetMapping("/detect")
    public ResponseEntity<DocumentMetadataResponse> detectDocumentType(@RequestParam("documentname") String documentname) {
        DocumentMetadataResponse metadata = documentFacade.detectFile("uploads/" + documentname);
        HttpStatus status = metadata.getStatus().startsWith("error") ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return new ResponseEntity<>(metadata, status);
    }

    /**
     * Returns the current status of a document in workflow
     * @param docuId id of document
     * @return status of document workflow
     */
    @GetMapping("workflow/{docuId}")
    public ResponseEntity<?> getStatus(@PathVariable long docuId){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Status status = workflow.checkAndUpdateStatus(optional.get());
        return ResponseEntity.ok().body(status);

    }

    /**
     * Creates a workflow using the id of the request user and a department list
     * @param docuId id of document to create workflow for
     * @param userId id of user creating request
     * @param idList String of ids of users that will need to sign the document
     * @return error code if request is not successful or 200 if request was successful
     * Separate the ids with ";" when creating the request body
     */
    @PutMapping("workflow/{docuId}/createByIds")
    public ResponseEntity<?> createWorkflow(@PathVariable long docuId, @RequestParam("userId") long userId, @RequestParam("idList") String idList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        if(idList == null || idList.equals(""))
            return ResponseEntity.status(406).body("Targets list is empty");
        if(!userService.validate(userId))
            return ResponseEntity.status(401).body("Not an admin");

        List<Long> ids = RequestBodyParser.convertIds(idList);
        try{
            workflow.createIdWorkflow(ids, optional.get());
        } catch (NoSuchElementException e){
            return ResponseEntity.status(406).body("User not found");
        }
        return ResponseEntity.ok().build();
    }

    /**
     * Creates a workflow using the id of the request user and a department list
     * @param docuId id of document to create workflow for
     * @param userId id of user creating request
     * @param emailList String of emails of users that will need to sign the document
     * @return error code if request is not successful or 200 if request was successful
     * Separate the emails with ";" when creating the request body
     */
    @PutMapping("workflow/{docuId}/createByEmail")
    public ResponseEntity<?> createWorkflowByEmails(@PathVariable long docuId, @RequestParam("userId") long userId, @RequestParam("emailList") String emailList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        if(emailList == null || emailList.equals(""))
            return ResponseEntity.status(406).body("Targets list is empty");
        if(!userService.validate(userId))
            return ResponseEntity.status(401).body("Not an admin");

        List<String> emails = RequestBodyParser.convert(emailList);
        try{
            workflow.createEmailWorkflow(emails, optional.get());
        } catch (NoSuchElementException e){
            return ResponseEntity.status(406).body("User not found");
        }
        return ResponseEntity.ok().build();
    }

    /**
     * Creates a workflow using the id of the request user and a department list
     * @param docuId id of document to create workflow for
     * @param userId id of user creating request
     * @param deptList String of departments that will need to sign the document
     * @return error code if request is not successful or 200 if request was successful
     * separate the department names with ";" when creating the request body
     */
    @PutMapping("workflow/{docuId}/createByDepts")
    public ResponseEntity<?> createWorkflowByDept(@PathVariable long docuId, @RequestParam("userId") long userId, @RequestParam("deptList") String deptList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        if(deptList == null || deptList.equals(""))
            return ResponseEntity.status(406).body("Targets not found");
        if(!userService.validate(userId))
            return ResponseEntity.status(401).body("Not an admin");

        List<Dept> depts = RequestBodyParser.convertDepts(deptList);
        try{
            workflow.createDeptWorkflow(depts, optional.get());
        } catch (NoSuchElementException e){
            return ResponseEntity.status(406).body("User not found");
        }
        return ResponseEntity.ok().build();
    }


}

