import com.doc.docusense.commons.DocumentMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class JpaDocumentRepository implements DocumentRepository {

    private final JpaRepository<DocumentMetadata, Long> repo;

    @Autowired
    public JpaDocumentRepository(JpaRepository<DocumentMetadata, Long> repo) {
        this.repo = repo;
    }

    @Override
    public DocumentMetadata getById(Long id) {
        return repo.findById(id).orElse(null);
    }

    @Override
    public boolean existsById(Long id) {
        return repo.existsById(id);
    }

    @Override
    public DocumentMetadata save(DocumentMetadata metadata) {
        return repo.save(metadata);
    }

    @Override
    public boolean deleteById(Long id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            return true;
        }
        return false;
    }

    @Override
    public List<DocumentMetadata> findAll() {
        return repo.findAll();
    }

    @Override
    public boolean update(Long id, DocumentMetadata updated) {
        if (!repo.existsById(id)) return false;
        updated.setId(id);
        repo.save(updated);
        return true;
    }

    public List<DocumentMetadata> findByUserEmail(String email){
        return repo.findAll(); //wrong implementation!
    }

    public List<DocumentMetadata> findByKeyword(String keyword){
        return repo.findAll(); //wrong implementation!
    }
}