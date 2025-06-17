package com.doc.docusense.repos;

import com.doc.docusense.commons.DocumentVersionDiff;
import com.doc.docusense.commons.DocumentVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentVersionDiffRepository extends JpaRepository<DocumentVersionDiff, Long> {

    Optional<DocumentVersionDiff> findByFromVersionAndToVersion(DocumentVersion fromVersion, DocumentVersion toVersion);

    List<DocumentVersionDiff> findByFromVersionOrToVersionOrderByCreatedAtDesc(DocumentVersion fromVersion, DocumentVersion toVersion);
}