package com.doc.docusense.repos;

import com.doc.docusense.commons.Custom_Status;
import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Signature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SignatureRepository extends JpaRepository<Signature, Long> {
    Optional<Signature> getSignatureByDocument_IdAndPersons_Id(long documentId, long userId);
    Optional<Signature> getSignatureByDocument_IdAndPersonsEmail(long documentId, String email);
    List<Signature> getSignaturesByDocument_Id(long documentId);

    Optional<Signature> getSignatureByDeptAndDocument_Id(Dept dept, Long docuId);
    List<Signature> findAllByDocumentIdAndIndex(long docuId, long status);

    List<Signature> findAllByPersonsId(long userId);
    List<Signature> findAllByPersonsEmail(String email);

    List<Signature> findAllByDept(Dept dept);
    Optional<Signature> findAllByDocumentIdAndIndexAndPersonsId(long docuId, long customStatusId, long personId);


    Optional<Signature> findAllByDocumentIdAndDept(long docuId, Dept dept);

    List<Signature> findAllByDocumentId(long docuId);
}
