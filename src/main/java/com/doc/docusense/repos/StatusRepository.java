package com.doc.docusense.repos;
import com.doc.docusense.commons.Custom_Status;
import com.doc.docusense.commons.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StatusRepository extends JpaRepository<Custom_Status, Long> {
    List<Custom_Status> findAllByDocumentId(long docuId);
    Optional<Custom_Status> findCustom_StatusByDocument_IdAndIndex(long docuId, long index);
    List<Custom_Status> findAllByDocumentIdAndAndName(long docuId, String name);
}
