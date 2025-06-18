package com.doc.docusense.controller;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Status;
import com.doc.docusense.converters.RequestBodyParser;
import com.doc.docusense.dto.DocumentMetadataDTO;
import com.doc.docusense.facade.DocumentFacade;
import com.doc.docusense.service.DocumentService;
import com.doc.docusense.service.UserService;
import com.doc.docusense.util.JwtTokenUtil;
import com.doc.docusense.workflow.Workflow;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    private final DocumentFacade documentFacade;
    private final Workflow workflow;
    private final UserService userService;
//    private final DocumentService documentService;

    @Autowired
    public DocumentController(DocumentFacade documentFacade, Workflow workflow, UserService userService, DocumentService documentService) {
        this.documentFacade = documentFacade;
        this.workflow = workflow;
        this.userService = userService;
//        this.documentService = documentService;
    }

    /**
     * Retrieves document based on given file path.
     *
     * This endpoint accepts a document path as a path variable and tries to detect the document
     * using the document facade. If the operation fails or returns an error status, a 400
     * Bad Request response is returned.
     *
     * @param path the path to the document
     * @return ResponseEntity containing the document metadata, or a Bad Request error message if retrieval fails
     */
    @GetMapping("/{path}")
    public ResponseEntity<?> getByPath(@PathVariable String path){
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User must be authenticated to access documents");
        }
        User currentUser = (User) auth.getPrincipal();
        Optional<com.doc.docusense.commons.User> user = userService.findByEmail(currentUser.getUsername());
        if (user.isPresent()) {
            DocumentMetadataDTO documentMetadataResponse = documentFacade.detectFile(path, user.get());
            if (documentMetadataResponse.getStatus().startsWith("error")) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Unexpected error: " + documentMetadataResponse.getStatus());
            }
            return ResponseEntity.ok(documentMetadataResponse.getDocumentMetadata());
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("User must be authenticated to access documents");
        }


    }

    /**
     * Deletes a document by its unique id.
     *
     * This endpoint looks up a document by id and attempts to delete it using the document facade.
     * In the case the document is not found, a 404 response is returned. If the deletion fails, a 400 response is returned.
     *
     * @param id the unique id of the document to be deleted
     * @return ResponseEntity containing the deleted document metadata, or an error response (which could be the 400 or 404 error message)
     */
    @DeleteMapping(path = {"/{id}"})
    public ResponseEntity<DocumentMetadata> delete(@PathVariable long id) {
        Optional<DocumentMetadata> delete = documentFacade.getById(id);
        if (delete.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        boolean isDeleted = documentFacade.delete(id);
        if (!isDeleted){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(delete.get());
    }

    /**
     * Retrieves all documents stored in the system.
     *
     * This endpoint returns a list of all document metadata available through the document facade.
     *
     * @return ResponseEntity containing a list of DocumentMetadata
     */
    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<DocumentMetadata>> getAll() {
        List<DocumentMetadata> documents = documentFacade.getAll();
        return ResponseEntity.ok(documents);
    }

    /**
     * Searches documents by a keyword in their filenames.
     *
     * This endpoint searches the stored documents for any that contain the given keyword
     * in their file name and returns a list of the matching documents.
     *
     * @param keyword the keyword to search for in document filenames
     * @return ResponseEntity containing a list of matching DocumentMetadata
     */
    @GetMapping("/search")
    public ResponseEntity<List<DocumentMetadata>> searchByKeyword(@RequestParam("keyword") String keyword) {
        List<DocumentMetadata> results = documentFacade.searchByFileNameKeyword(keyword);
        return ResponseEntity.ok(results);
    }

    /**
     * Retrieves all documents associated with a user's email.
     *
     * This endpoint returns a list of documents signed by the user identified by the given email.
     *
     * @param email the email address of the user
     * @return ResponseEntity containing a list of DocumentMetadata which are related to user
     */
    @GetMapping("/user/{email}")
    public ResponseEntity<List<DocumentMetadata>> getDocumentsByUser(@PathVariable String email) {
        List<DocumentMetadata> documents = documentFacade.getDocumentsByUser(email);
        return ResponseEntity.ok(documents);
    }

    /**
     * Retrieves documents filtered by the document extension.
     *
     * This endpoint returns a list of documents that have the specified document extension (for instance pdf, docx, txt).
     *
     * @param extension the document extension to filter by
     * @return ResponseEntity containing a list of matching DocumentMetadata
     */
    @GetMapping("/extensions/{extension}")
    public ResponseEntity<List<DocumentMetadata>> getDocumentsByExtension(@PathVariable String extension){
        List<DocumentMetadata> documents = documentFacade.getDocumentsByExtension(extension);
        return ResponseEntity.ok(documents);
    }


    /**
     * Handles the uploading of a document to the server.
     *
     * This endpoint accepts a multipart form file (e.g., from a form or API call)
     * and attempts to save it using the DocumentFacade.
     * It returns a success message with metadata if the upload succeeds, or a 500 error if an error occurs.
     *
     * @param file the uploaded document as a MultipartFile (from the request parameter "document")
     * @return ResponseEntity containing a success message with metadata, or an error message (500)
     */
    @PostMapping("/upload")
    public ResponseEntity<String> uploadDocument(@RequestParam("document") MultipartFile file) {
        // Output the file info
        System.out.println("🔄 Upload endpoint hit - File: " + file.getOriginalFilename());
        System.out.println("📏 File size: " + file.getSize());
        System.out.println("🏷️ File content type: " + file.getContentType());

        // Check authentication
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("👤 Current user: " + (auth != null ? auth.getName() : "anonymous"));

        User currentUser = (User) auth.getPrincipal();
        Optional<com.doc.docusense.commons.User> user = userService.findByEmail(currentUser.getUsername());
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body("User must be authenticated to upload documents");
        }
        try {
            // Successful upload
            DocumentMetadataDTO savedPath = documentFacade.saveFile(file, user.get());
            System.out.println("✅ Facade returned: " + savedPath.toString());
            return ResponseEntity.ok("Uploaded successfully: " + savedPath.toString());

        } catch (IOException e) {
            // File saving fails (IO exception)
            System.err.println("❌ Error in upload: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error saving file: " + e.getMessage());

        } catch (Exception e) {
            // Unexpected internal errors
            System.err.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Unexpected error: " + e.getMessage());
        }
    }

    /**
     * Detects and retrieves the metadata of a specified document based on its filename.
     *
     * This endpoint processes a GET request with the filename as a query parameter,
     * locates the document, and returns its metadata (e.g., size, type, status).
     *
     * @param filename the name of the document file to detect
     * @return  ResponseEntity containing DocumentMetadataDTO with file details and HTTP status
     */
    @GetMapping("/detect")
    public ResponseEntity<DocumentMetadataDTO> detectDocumentType(@RequestParam("filename") String filename) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getPrincipal() == null) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }
        User currentUser = (User) auth.getPrincipal();
        Optional<com.doc.docusense.commons.User> user = userService.findByEmail(currentUser.getUsername());
        if (user.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.UNAUTHORIZED);
        }

        DocumentMetadataDTO metadata = documentFacade.detectFile(filename, user.get());
        HttpStatus status = metadata.getStatus().startsWith("error") ? HttpStatus.BAD_REQUEST : HttpStatus.OK;
        return new ResponseEntity<>(metadata, status);
    }

    /**
     * Updates then returns the current status of a document in workflow
     * @param docuId id of document
     * @return status of document workflow
     */
    @GetMapping("/workflow/{docuId}")
    public ResponseEntity<?> getStatus(@PathVariable long docuId){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        if(optional.get().isCustom_workflow())
        {
            String status = workflow.checkAndUpdateCustomStatus(optional.get());
            return ResponseEntity.ok().body(status);
        }
        Status status = workflow.checkAndUpdateStatus(optional.get());
        return ResponseEntity.ok().body(status);

    }

    /**
     * deprecated
     * Creates a workflow using the id of the request user and a department list
     * @param docuId id of document to create workflow for
     * @param userId id of user creating request
     * @param idList String of ids of users that will need to sign the document
     * @return error code if request is not successful or 200 if request was successful
     * Separate the ids with ";" when creating the request body
     */
    @PutMapping("/workflow/{docuId}/createByIds")
    public ResponseEntity<?> createWorkflow(@PathVariable long docuId, @RequestParam("userId") long userId, @RequestParam("idList") String idList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);

        // File not found
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");

        // User not found
        Optional<com.doc.docusense.commons.User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");

        // Signing users list is empty
        if(idList == null || idList.equals(""))
            return ResponseEntity.status(406).body("Targets list is empty");

        // User is NOT an admin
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
    @PutMapping("/workflow/{docuId}/createByEmail")
    public ResponseEntity<?> createWorkflowByEmails(@PathVariable long docuId, @RequestParam("userId") long userId, @RequestParam("emailList") String emailList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);

        // File not found
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");

        // User not found
        Optional<com.doc.docusense.commons.User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");

        // Signing users' emails list is empty
        if(emailList == null || emailList.equals(""))
            return ResponseEntity.status(406).body("Targets list is empty");

        // User is NOT an admin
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
    @PutMapping("/workflow/{docuId}/createByDepts")
    public ResponseEntity<?> createWorkflowByDept(@PathVariable long docuId, @RequestParam("userId") long userId, @RequestParam("deptList") String deptList){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);

        // File not found
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");

        // User not found
        Optional<com.doc.docusense.commons.User> optionalUser = userService.getUserById(userId);
        if(optionalUser.isEmpty())
            return ResponseEntity.status(406).body("User not found");

        // Signing users' departments list is empty
        if(deptList == null || deptList.equals(""))
            return ResponseEntity.status(406).body("Targets not found");

        // User is NOT an admin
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

    /**
     * Gets all the files associated with a user
     * @param request http request
     * @return a list of all files
     * right now it does not include uploaded by you
     */
    @GetMapping("/mine")
    public ResponseEntity<?> getMyFiles(HttpServletRequest request) {
        String userEmail = JwtTokenUtil.extractEmail(JwtTokenUtil.extractToken(request));
        Optional<com.doc.docusense.commons.User> user = userService.findByEmail(userEmail);
        if (user.isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }
        try {
            List<DocumentMetadata> workflowDocs = workflow.getAllMine(userEmail);
            List<DocumentMetadata> uploadedDocs = documentFacade.getDocumentsByUploader(user.get());
            Set<DocumentMetadata> combinedDocs = new HashSet<>();
            combinedDocs.addAll(workflowDocs);
            combinedDocs.addAll(uploadedDocs);

            // Convert back to List if needed, or return the Set directly
            return ResponseEntity.ok().body(new ArrayList<>(combinedDocs));

        } catch (NoSuchElementException e)
        {
            return ResponseEntity.status(404).body("Files not found");
        }
    }

    /**
     * Retrieves the metadata of a document by its unique id.
     * Used for the html pages.
     * @param id id of the document metadata in the database
     * @return
     */
    @GetMapping("/metadata/{id}")
    public ResponseEntity<DocumentMetadataDTO> getDocumentMetadata(@PathVariable long id) {
        Optional<DocumentMetadata> document = documentFacade.getById(id);
        if (document.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DocumentMetadata doc = document.get();
        DocumentMetadataDTO dto = new DocumentMetadataDTO();
        dto.setDocumentMetadata(doc);
        return ResponseEntity.ok(dto);
    }

    /**
     * Creates a custom workflow for a document.
     * @param docuId id of the document to create the workflow for
     * @param request REST request passed
     * @return response to creating workflow
     */
    @PutMapping("/{docuId}/customWdocuId")
    public ResponseEntity<String> createMixedCustomWorkflow(@PathVariable long docuId, HttpServletRequest request) {
        // Extract the string parameter from the request
        String title = request.getParameter("title");
        String emails = request.getParameter("emails");
        String depts = request.getParameter("depts");
        return creatingCustomWorkflow(title, emails, depts, docuId);
    }

    /**
     * Creates a custom workflow of recipients for a document using Email list.
     * @param docuId id of the document to create the workflow for
     * @param request REST request passed
     * @return response to creating workflow
     */
    @PutMapping("/{docuId}/customWdocuIdEmail")
    public ResponseEntity<String> createEmailCustomWorkflow(@PathVariable long docuId, HttpServletRequest request) {
        // Extract the string parameter from the request
        String title = request.getParameter("title");
        String emails = request.getParameter("emails");
        return creatingCustomWorkflow(title, emails, null, docuId);
    }

    /**
     * Creates a custom workflow of recipients for a document using Department list.
     * @param docuId id of the document to create the workflow for
     * @param request REST request passed
     * @return response to creating workflow
     */
    @PutMapping("/{docuId}/customWdocuIdDept")
    public ResponseEntity<String> createDeptsCustomWorkflow(@PathVariable long docuId, HttpServletRequest request) {
        // Extract the string parameter from the request
        String title = request.getParameter("title");
        String depts = request.getParameter("depts");
        return creatingCustomWorkflow(title, null, depts, docuId);
    }

    /**
     * Adds custom workflow to the custom_status database.
     * @param title title of the document.
     * @param emails list of emails to send to.
     * @param depts list of departments to send to.
     * @param docuId id of the document to add the workflow to.
     * @return response to creating workflow. 400, 404, 405, 500 if something goes wrong.
     */
    private ResponseEntity<String> creatingCustomWorkflow(String title, String emails, String depts, long docuId){
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);
        // File not found
        if (optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        // Validate that the parameter exists
        if (title == null || title.trim().isEmpty()) {
            return ResponseEntity.status(400).body("Missing required parameter: title");
        }
        if (!workflow.eStatusByDocAndName(optional.get(), title)){
            return ResponseEntity.status(405).body("Status already exists.");
        }
        try {
            // Convert the string using the static method
            List<String> emailsL = new ArrayList<>();
            if (emails != null && !emails.trim().isEmpty())
                emailsL = RequestBodyParser.convert(emails);

            List<Dept> deptsL = new ArrayList<>();
            if (depts != null && !depts.trim().isEmpty())
                deptsL = RequestBodyParser.convertDepts(depts);

            DocumentMetadata docu = optional.get();
            docu.setMax_index(docu.getMax_index() + 1);
            System.out.println("made to before workflow");
            workflow.addCustomStatus(docu, title, emailsL, deptsL);
            return ResponseEntity.ok("Email workflow created successfully");

        } catch (Exception e) {
            return ResponseEntity.status(500).body("Error creating email workflow: " + e.getMessage());
        }
    }

    /**
     * Reevaluates a document along the workflow, if rejected.
     * @param docuId id of the document to reevaluate.
     * @param request REST request passed.
     * @return response to reevaluation. 203 if the document is reevaluated, 404 if the document is not found.
     */
    @PostMapping("/{docuId}/reset")
    public ResponseEntity<String> reset(@PathVariable long docuId, HttpServletRequest request) {
        // Extract the string parameter from the request
        String userEmail = JwtTokenUtil.extractEmail(JwtTokenUtil.extractToken(request));
        Optional<DocumentMetadata> optional = documentFacade.getById(docuId);

        // File not found
        if(optional.isEmpty())
            return ResponseEntity.status(404).body("File not found");
        // Validate that the parameter exists
        if (userEmail == null || userEmail.trim().isEmpty()) {
            return ResponseEntity.status(404).body("User not found");
        }

        workflow.reapprove(optional.get());
        return ResponseEntity.status(203).body("Document reevaluation has started");


    }
}

