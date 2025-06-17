package com.doc.docusense.repos;

import com.doc.docusense.commons.DocumentMetadata;
import com.doc.docusense.commons.DocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentVersionRepository extends JpaRepository<DocumentVersion, Long> {

    List<DocumentVersion> findByDocumentOrderByVersionNumberDesc(DocumentMetadata document);

    Optional<DocumentVersion> findByDocumentAndVersionNumber(DocumentMetadata document, Integer versionNumber);

    Optional<DocumentVersion> findByDocumentAndIsCurrentVersionTrue(DocumentMetadata document);

    @Query("SELECT MAX(v.versionNumber) FROM DocumentVersion v WHERE v.document = :document")
    Optional<Integer> findMaxVersionNumber(@Param("document") DocumentMetadata document);

    List<DocumentVersion> findByDocumentAndVersionNumberBetween(DocumentMetadata document, Integer startVersion, Integer endVersion);

    Optional<DocumentVersion> findByChecksum(String checksum);
}