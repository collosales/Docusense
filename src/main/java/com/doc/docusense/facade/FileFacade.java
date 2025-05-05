package com.doc.docusense.facade;

import com.doc.docusense.dto.FileMetadataResponse;
import com.doc.docusense.service.FileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Component
public class FileFacade {

    private final FileService fileService;

    @Autowired
    public FileFacade(FileService fileService) {
        this.fileService = fileService;
    }

    public String saveFile(MultipartFile file) throws IOException {
        return fileService.save(file);
    }

    public FileMetadataResponse detectFile(String filePath) {
        return fileService.detect(filePath);
    }

}
