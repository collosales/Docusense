package com.doc.docusense.controller;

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

    @GetMapping("workflow/{docuId}")
    public ResponseEntity<?> getStatus(@PathVariable long docuId){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        return ResponseEntity.ok().body(optional.get().getStatus());

    }

    /**
     *
     * @param docuId
     * @param userId
     * @param idList
     * @return
     */
    @PutMapping("workflow/{docuId}/createByIds")
    public ResponseEntity<?> createWorkflow(@PathVariable long docuId, @RequestBody long userId, @RequestBody String idList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        Optional<User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");
        if(idList == null || idList.equals(""))
            return ResponseEntity.status(406).body("Targets not found");
        User admin = optionalUser.get();
        if(!admin.isAdmin())
            return ResponseEntity.status(401).body("Not an admin");

        List<Long> ids = RequestBodyParser.convertIds(idList);
        try{
            workflow.createIdWorkflow(ids, optional.get());
        } catch (NoSuchElementException e){
            return ResponseEntity.status(406).body("User not found");
        }
        return ResponseEntity.ok().build();
    }

}

