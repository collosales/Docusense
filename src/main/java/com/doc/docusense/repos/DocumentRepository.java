package com.doc.docusense.repos;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentRepository  extends JpaRepository<DocumentMetadata, Long> {
    Optional<DocumentMetadata> getDocumentMetadataById(long documentID);
    List<DocumentMetadata> findDocumentMetadataByExtensionContaining(String extension);
    boolean deleteById(long documentID);
    @Query("SELECT s.document FROM Signature s WHERE s.persons.email = :email")
    List<DocumentMetadata> findDocumentsByUserEmail(@Param("email") String email);
    List<DocumentMetadata> findByFilenameContains(String keyword);
    Optional<DocumentMetadata> getDocumentMetadataByPath(String path);
    List<DocumentMetadata> findDocumentMetadataByUploaderId(long id);


}
