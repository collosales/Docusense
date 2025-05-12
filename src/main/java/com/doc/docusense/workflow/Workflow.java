package com.doc.docusense.workflow;

import com.doc.docusense.commons.Dept;
import com.doc.docusense.commons.Signature;
import com.doc.docusense.commons.User;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.SignatureRepository;
import com.doc.docusense.repos.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Workflow {
    private transient final UserRepository userRepo;
    private transient final DocumentRepository docuRepo;
    private transient final SignatureRepository signRepo;

    public Workflow(UserRepository userRepo, DocumentRepository docuRepo, SignatureRepository signRepo) {
        this.userRepo = userRepo;
        this.docuRepo = docuRepo;
        this.signRepo = signRepo;
    }

//    public boolean createWorkflow(List<String> personNameList, Long docuId){
//        for(String name : personNameList){
//            User user = userRepo.findBySurname(name).get();
//            Signature sign = new Signature(docuId, user);
//            signRepo.save(sign);
//        }
//        return true;
//    }
//
//    public boolean createDeptWorkflow(List<Dept> deptList, Long docuId){
//        for(Dept dept : deptList){
//            Signature sign = new Signature(docuId, dept);
//            signRepo.save(sign);
//        }
//        return true;
//    }

    public boolean hasSigned(String personName, Long docuId){
        User user = userRepo.findBySurname(personName).get();
        Signature sign = signRepo.getSignatureByDocumentIdAndPersonsId(docuId, user.getId()).get();
        sign.updateSigned();
        signRepo.save(sign);
        return true;
    }
}
