package com.docusense.ai_microservice.controller;

import com.docusense.ai_microservice.common.DocumentData;
import com.docusense.ai_microservice.service.DocumentDataService;
import com.docusense.ai_microservice.service.GooGAIService;
import com.docusense.ai_microservice.service.OPENAI_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/ai/")
public class DocumentDataController {

    private final DocumentDataService dataService;
    //private final OPENAI_Service ai_service;
    private final GooGAIService ai_service;

    /*@Autowired
    public DocumentDataController(DocumentDataService dataService, OPENAI_Service ai_service) {
        this.dataService = dataService;
        this.ai_service = ai_service;
    }*/

    @Autowired
    public DocumentDataController(DocumentDataService dataService, GooGAIService ai_service) {
        this.dataService = dataService;
        this.ai_service = ai_service;
    }

    @PutMapping("/{id}/summary")
    public ResponseEntity<?> getSummaryById(@PathVariable long id, @RequestBody String path){
        DocumentData data;
        try {
            data = dataService.getDocuData(id);
            if(data.getSummary() != null){
                return ResponseEntity.status(200).body(dataService.readFile(path));
            }
            String s = ai_service.summarize(path);
            System.out.println("Summary :" + s);
            String fileName = dataService.pathParser(path).getLast();
            String summaryPath = dataService.saveSummaryToFile(fileName, s);
            data.setSummary(summaryPath);
            dataService.update(data);
            return ResponseEntity.ok().body(data.getSummary());
        } catch (NoSuchElementException e){
            String fileName = dataService.pathParser(path).getLast();
            data = dataService.makeDocuDataWS(id, path, ai_service.summarize(path), fileName);
        } catch (IOException e){
            System.out.println("Bad path");
            return ResponseEntity.status(505).body("Bad path");
        }
        return ResponseEntity.ok().body(data.getSummary());
    }


}
