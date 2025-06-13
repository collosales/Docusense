package com.docusense.ai_microservice.controller;

import com.docusense.ai_microservice.common.DocumentData;
import com.docusense.ai_microservice.service.DocumentDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/ai/")
public class DocumentDataController {

    private final DocumentDataService dataService;

    @Autowired
    public DocumentDataController(DocumentDataService dataService) {
        this.dataService = dataService;
    }

    @GetMapping("/{id}/summary")
    public ResponseEntity<?> getSummaryById(@PathVariable long id, @RequestParam String path){
        DocumentData data;
        try {
            data= dataService.getDocuData(id);
            return ResponseEntity.ok().body(data.getSummary());
        } catch (NoSuchElementException e){
            data = dataService.makeDocuData(id, path);
        }
        return ResponseEntity.ok().body(data.getSummary());
    }
}
