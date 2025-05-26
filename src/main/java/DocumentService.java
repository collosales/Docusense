import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.Status;
import com.doc.docusense.repos.DocumentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DocumentService {

    private final DocumentRepository repo;

    public DocumentService(DocumentRepository repo) {
        this.repo = repo;
    }

    public DocumentMetadata getById(Long id) {
        return this.repo.getById(id);
    }

    public DocumentMetadata post(DocumentMetadata documentMetaData) {
        DocumentMetadata document = repo.save(documentMetaData);
        return this.repo.getById(document.getId());
    }

    public boolean isValidDocument(DocumentMetadata documentMetaData) {
        if (documentMetaData == null || documentMetaData.getId() < 0){
            return false;
        }
        String filename = documentMetaData.getFilename();
        String extension = documentMetaData.getExtension();
        return filename != null && !filename.isEmpty() &&
               extension != null && !extension.isEmpty();
    }

    public boolean update(long id, DocumentMetadata documentMetadata) {
        if (!repo.existsById(id)){
            return false;
        }
        return repo.update(id, documentMetadata);
    }

    public boolean delete(long id) {
        if (!repo.existsById(id)){
            return false;
        }
        return repo.deleteById(id);
    }

    public List<DocumentMetadata> getAll() {
        return repo.findAll();
    }

    public boolean updateStatus(long id, Status status) {
        DocumentMetadata documentMetadata = repo.getById(id);
        if (documentMetadata == null){
            return false;
        }

        //something with the status
        repo.save(documentMetadata);
        return true;
    }


    public List<DocumentMetadata> searchByKeyword(String keyword) {
        return repo.findByFileNameKeyword(keyword);
    }


    public List<DocumentMetadata> getDocumentsByUser(String email) {
        return repo.findByUserEmail(email);
    }
}
