package com.doc.docusense.repos;

import com.doc.docusense.commons.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository  extends JpaRepository<DocumentMetadata, Long> {
    Optional<DocumentMetadata> getDocumentMetadataById(long documentID);

    boolean deleteById(long documentID);
    List<DocumentMetadata> findByUserEmail(String email);
    List<DocumentMetadata> findByFileNameKeyword(String keyword);
}
