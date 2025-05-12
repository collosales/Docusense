package com.doc.docusense.repos;

import commons.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository  extends JpaRepository<DocumentMetadata, Long> {
}
