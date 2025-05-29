package com.doc.docusense.workflow;

import com.doc.docusense.commons.*;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.SignatureRepository;
import com.doc.docusense.repos.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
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

    /**
     * Method creates a workflow based on a email list provided
     * then saves the document and signatures in the db
     * @param emailList list of emails of users who need to approve the document
     * @param docu document to create workflow on
     * @return true if success
     * throws a NoSuchElementException if users are not found
     */
    public boolean createEmailWorkflow(List<String> emailList, DocumentMetadata docu){
        for(String name : emailList){
            User user = userRepo.findByEmail(name).get();
            Signature sign = new Signature(docu, user);
            signRepo.save(sign);
        }
        docu.setStatus(Status.IN_REVIEW);
        docuRepo.save(docu);
        return true;
    }

    /**
     * Method creates a workflow based on a email list provided
     * then saves the document and signatures in the db
     * @param idList list of Ids of users who need to approve the document
     * @param docu document to create workflow on
     * @return true if success
     * throws a NoSuchElementException if users are not found
     */
    public boolean createIdWorkflow(List<Long> idList, DocumentMetadata docu){
        for(Long l : idList){
            User user = userRepo.getUserById(l).get();
            Signature sign = new Signature(docu, user);
            signRepo.save(sign);
        }
        docu.setStatus(Status.IN_REVIEW);
        docuRepo.save(docu);
        return true;
    }

    /**
     * Method creates a workflow based on a department list provided
     * then saves the document and signatures in the db
     * @param deptList list of depts of users who need to approve the document
     * @param docu document to create workflow on
     * @return true if success
     * right now we could have 2 financial approvals, but the same user approves twice
     * this is an edge case and we will fix it later
     */
    public boolean createDeptWorkflow(List<Dept> deptList, DocumentMetadata docu){
        for(Dept dept : deptList){
            Signature sign = new Signature(docu, dept);
            signRepo.save(sign);
        }
        docu.setStatus(Status.IN_REVIEW);
        docuRepo.save(docu);
        return true;
    }

    /**
     * Method creates a workflow based on a department list provided
     * then saves the document and signatures in the db
     * @param email email of user who approves the document
     * @param docu document to be signed
     * @return true if success
     * throws a NoSuchElementException if signature is not found
     */
    public boolean hasSigned(String email, DocumentMetadata docu){
        //User user = userRepo.findByEmail(email).get();
        //Signature sign = signRepo.getSignatureByDocument_IdAndPersons_Id(docu.getId(), user.getId()).get();
        Signature sign = signRepo.getSignatureByDocument_IdAndPersonsEmail(docu.getId(), email).get();
        sign.setSigned(true);
        signRepo.save(sign);
        return true;
    }

    /**
     * Method creates a workflow based on a department list provided
     * then saves the document and signatures in the db
     * @param email email of user who approves the document
     * @param docuId id of document to be signed
     * @return true if success
     * throws a NoSuchElementException if signature is not found
     */
    public boolean hasSignedDocuId(String email, Long docuId){
        //User user = userRepo.findByEmail(email).get();
        //Signature sign = signRepo.getSignatureByDocument_IdAndPersons_Id(docu.getId(), user.getId()).get();
        Signature sign = signRepo.getSignatureByDocument_IdAndPersonsEmail(docuId, email).get();
        sign.setSigned(true);
        signRepo.save(sign);
        return true;
    }

    public boolean hasSignedDept(Dept dept, Long docuId){
        Signature sign = signRepo.getSignatureByDeptAndDocument_Id(dept, docuId).get();
        sign.setSigned(true);
        signRepo.save(sign);
        return true;
    }

    /**
     * Method that checks, updates and returns a document's status
     * based on signatures
     * @param docu document to check etc.
     * @return the true current status
     * right now a document cannot be rejected
     * we will fix this later also
     */
    public Status checkAndUpdateStatus(DocumentMetadata docu){
        ArrayList<Signature> signs = (ArrayList<Signature>) signRepo.getSignaturesByDocument_Id(docu.getId());
        boolean all = true;
        if(signs.isEmpty())
            return Status.UPLOADED;
        for(Signature sign : signs)
            if(!sign.isSigned()){
                all = false;
                break;
            }
        if(all)
            return Status.COMPLETED;
        else
            return Status.IN_REVIEW;
    }
}
