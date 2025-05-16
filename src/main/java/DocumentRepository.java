import com.doc.docusense.commons.DocumentMetadata;

import java.util.List;

public interface DocumentRepository {
    DocumentMetadata getById(Long id);
    boolean existsById(Long id);
    DocumentMetadata save(DocumentMetadata metadata);
    boolean deleteById(Long id);
    List<DocumentMetadata> findAll();
    boolean update(Long id, DocumentMetadata updated);
    List<DocumentMetadata> findByUserEmail(String email);
    List<DocumentMetadata> findByKeyword(String keyword);
}
