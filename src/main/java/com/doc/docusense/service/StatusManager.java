package com.doc.docusense.service;

import com.doc.docusense.commons.Custom_Status;
import com.doc.docusense.repos.StatusRepository;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class StatusManager {
    public StatusRepository statusRepository;

    public StatusManager(StatusRepository statusRepository) {
        this.statusRepository = statusRepository;
    }







}
