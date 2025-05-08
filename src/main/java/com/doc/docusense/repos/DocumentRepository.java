package com.doc.docusense.repos;

import com.doc.docusense.FileMetadataResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentRepository  extends JpaRepository<FileMetadataResponse, Long> {
}
