package com.docusense.ai_microservice.Repo;


import com.docusense.ai_microservice.common.DocumentData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface DocumentDataRepository  extends JpaRepository<DocumentData, Long> {
    Optional<DocumentData> getDocumentDataByDocuId(long docuId);
}
