package com.docusense.ai_microservice.service;

import com.docusense.ai_microservice.Repo.DocumentDataRepository;
import com.docusense.ai_microservice.common.DocumentData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
public class DocumentDataService {

    @Autowired
    private final DocumentDataRepository docuRepo;

    @Autowired
    public DocumentDataService(DocumentDataRepository docuRepo) {
        this.docuRepo = docuRepo;
    }

    public DocumentData getDocuData(long Id) throws NoSuchElementException {
        return docuRepo.getDocumentDataByDocuId(Id).get();
    }

    public DocumentData makeDocuData(long Id, String path) throws NoSuchElementException {
        DocumentData data = new DocumentData(Id, path);
        return docuRepo.save(data);
    }
}
