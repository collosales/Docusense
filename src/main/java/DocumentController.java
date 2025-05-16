import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Status;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    protected final DocumentService service;

    @Autowired
    public DocumentController(DocumentService service){
        this.service = service;
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentMetadata> getById(@PathVariable long id){
        DocumentMetadata documentMetadata = service.getById(id);
        if (documentMetadata == null){
            return ResponseEntity.badRequest().build();
        }
        return ResponseEntity.ok(documentMetadata); //too generiek?
    }

    @PostMapping(path = {"", "/"})
    public ResponseEntity<DocumentMetadata> add(@RequestBody DocumentMetadata documentMetaData) {
        if (!service.isValidDocument(documentMetaData)){
            return ResponseEntity.badRequest().build(); //too generic?
        }
        DocumentMetadata post = service.post(documentMetaData);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @PutMapping("/{id}")  //do you want to provide the id already or not?
    public ResponseEntity<Void> update(@PathVariable long id, @RequestBody DocumentMetadata documentMetadata) {
        if (!service.isValidDocument(documentMetadata)){
            return ResponseEntity.badRequest().build();
        }
        boolean update = service.update(id, documentMetadata);
        if (!update){
            return ResponseEntity.notFound().build();
        }
        //to complement

        return ResponseEntity.ok().build();

    }

    @DeleteMapping(path = {"/{id}"})
    public ResponseEntity<DocumentMetadata> delete(@PathVariable long id) {
        DocumentMetadata delete = service.getById(id);
        if (delete == null){
            return ResponseEntity.notFound().build();
        }
        boolean isDeleted = service.delete(id);
        if (!isDeleted){
            return ResponseEntity.badRequest().build();
        }

        // to complement

        return ResponseEntity.ok(delete);
    }

    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<DocumentMetadata>> getAll() {
        List<DocumentMetadata> documents = service.getAll();
        return ResponseEntity.ok(documents);
    }


//    @PutMapping("/{id}/workflow")
//    public ResponseEntity<Void> defineWorkflow(@PathVariable long id) {
//        boolean work = service.defineWorkflow(id, workflow);
//        return work ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
//    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable long id) {
        Status status = null; //method given by tudor for security reasons
        boolean updated = service.updateStatus(id, status);
        return updated ? ResponseEntity.ok().build() : ResponseEntity.badRequest().build();
    }

    @GetMapping(path = {"", "/"})
    public ResponseEntity<List<DocumentMetadata>> searchByKeyword(@RequestParam String keyword) {
        List<DocumentMetadata> results = service.searchByKeyword(keyword);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<List<DocumentMetadata>> getDocumentsByUser(@PathVariable String email) {
        List<DocumentMetadata> documents = service.getDocumentsByUser(email);
        return ResponseEntity.ok(documents);
        //might have to do some encoding with @ in email as it is a pathvariable
    }

}






