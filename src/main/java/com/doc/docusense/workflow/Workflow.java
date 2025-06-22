package com.doc.docusense.workflow;

import com.doc.docusense.commons.*;
import com.doc.docusense.repos.DocumentRepository;
import com.doc.docusense.repos.SignatureRepository;
import com.doc.docusense.repos.StatusRepository;
import com.doc.docusense.repos.UserRepository;
import com.doc.docusense.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class Workflow {
    private transient final UserRepository userRepo;
    private transient final DocumentRepository docuRepo;
    private transient final SignatureRepository signRepo;
    private transient final StatusRepository statusRepository;
    private final NotificationService notificationService;
    @Autowired
    public Workflow(UserRepository userRepo, DocumentRepository docuRepo, SignatureRepository signRepo,
                    StatusRepository statusRepository, NotificationService notificationService) {
        this.userRepo = userRepo;
        this.docuRepo = docuRepo;
        this.signRepo = signRepo;
        this.statusRepository = statusRepository;
        this.notificationService = notificationService;

    }

    /**
     * Method creates a workflow based on an email list provided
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

            // generate notification
            Notification notif = new Notification();
            notif.setRecipient(user);
            notif.setDocument(docu);
            notif.setSignature(sign);
            notif.setMessage("📄 You have been assigned to sign the document \"" + docu.getFilename() + "\".");
            notif.setRead(false);
            notif.setNotified_at(LocalDateTime.now());

            notificationService.createNotification(notif);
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

            // generate notification
            Notification notif = new Notification();
            notif.setRecipient(user);
            notif.setDocument(docu);
            notif.setSignature(sign);
            notif.setMessage("📄 You have been assigned to sign the document \"" + docu.getFilename() + "\".");
            notif.setRead(false);
            notif.setNotified_at(LocalDateTime.now());

            notificationService.createNotification(notif);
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

            // generate notifications for all users in the mentioned departments
            List<User> users = userRepo.findByDept(dept);

            for(User user : users) {
                Notification notif = new Notification();
                notif.setDocument(docu);
                notif.setSignature(sign);
                notif.setMessage("📄 Your department has been assigned to sign the document \"" + docu.getFilename() + "\".");
                notif.setRead(false);
                notif.setNotified_at(LocalDateTime.now());
                notif.setRecipient(user);
                notificationService.createNotification(notif);
            }
        }
        docu.setStatus(Status.IN_REVIEW);
        docuRepo.save(docu);
        return true;
    }

    /**
     * Marks the signature as signed for the user with the given email on the specified document.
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

        // generate notification
        Notification notif = new Notification();
        notif.setRecipient(userRepo.findByEmail(email).get());
        notif.setDocument(docu);
        notif.setSignature(sign);
        notif.setMessage("✅ You have successfully signed the document \"" + docu.getFilename() + "\".");
        notif.setRead(false);
        notif.setNotified_at(LocalDateTime.now());

        notificationService.createNotification(notif);

        return true;
    }

    /**
     * deprecated
     * Signs based on document and department
     * @param email email of user who approves the document
     * @param docuId id of document to be signed
     * @return true if success
     * throws a NoSuchElementException if signature is not found
     */
    public boolean hasSignedDocuId(String email, Long docuId){
        Signature sign = signRepo.getSignatureByDocument_IdAndPersonsEmail(docuId, email).get();
        sign.setSigned(true);
        signRepo.save(sign);
        return true;
    }

    /**
     * deprecated
     * @param dept don't
     * @param docuId use
     * @return this
     */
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
     */
    public Status checkAndUpdateStatus(DocumentMetadata docu){
        ArrayList<Signature> signs = (ArrayList<Signature>) signRepo.getSignaturesByDocument_Id(docu.getId());
        if(signs.isEmpty()) {
            docu.setStatus(Status.UPLOADED);
            docuRepo.save(docu);
            return Status.UPLOADED;
        }
        for(Signature sign : signs)
            if(!sign.isSigned())
                return Status.IN_REVIEW;

        docu.setStatus(Status.COMPLETED);
        docuRepo.save(docu);

        // generate notifications for all users who signed the document if COMPLETED
        for (Signature sign : signs) {
            if(sign.getPersons() != null) {
                User user = sign.getPersons();
                Notification notif = new Notification();
                notif.setRecipient(user);
                notif.setDocument(docu);
                notif.setSignature(sign);
                notif.setMessage("✅ The document \"" + docu.getFilename() + "\" has been signed by everyone assigned.");
                notif.setRead(false);
                notif.setNotified_at(LocalDateTime.now());

                notificationService.createNotification(notif);
            }
        }


        return Status.COMPLETED;
    }

    /**
     * Method that checks, updates and returns a document's status
     * based on signatures (for CUSTOM WORKFLOWS)
     * @param docu document to check etc.
     * @return the true current status
     */
    public String checkAndUpdateCustomStatus(DocumentMetadata docu){
        Optional<Custom_Status> status = statusRepository.findCustom_StatusByDocument_IdAndIndex(docu.getId(), docu.getStatus_index());
        List<Signature> targets = signRepo.findAllByDocumentIdAndIndex(docu.getId(), status.get().getIndex());
        boolean all = true;
        if(targets.isEmpty()) {
            docu.setStatus(Status.UPLOADED);
            docuRepo.save(docu);
            return "UPLOADED";
        }
        else {
            docu.setStatus(Status.IN_REVIEW);
            docuRepo.save(docu);
        }
        for(Signature s : targets){
            if(!s.isSigned()) {
                all = false;
                break;
            }
        }
        String ret = statusRepository.findCustom_StatusByDocument_IdAndIndex(docu.getId(), docu.getStatus_index()).get().getName();
        if(all) {
            if(docu.getStatus_index() == docu.getMax_index())
            {
                docu.setStatus(Status.COMPLETED);
                docuRepo.save(docu);
                return "COMPLETED";
            }
            docu.setStatus_index(docu.getStatus_index() + 1);
            docuRepo.save(docu);
            Optional<Custom_Status> cs = statusRepository.findCustom_StatusByDocument_IdAndIndex(docu.getId(), docu.getStatus_index());
            ret = cs.get().getName();
            List<Signature> new_targets = signRepo.findAllByDocumentIdAndIndex(docu.getId(), docu.getStatus_index());
            for(Signature s : new_targets){
                s.setEnabled(true);
                signRepo.save(s);
            }
        }
        return ret;
    }

    /**
     * This method can sign any signature for any document
     * given it's enabled
     * for non - custom workflow files : just signs
     * for custom workflow files, also checks if it's enabled
     * first it tries to sign based on your email
     * if it cannot find it, it will try to sign based on your dept
     * !Repeated signing will not do multiple signatures
     * aka if my dept is Legal and the document has signatures for me and legal
     * me signing twice will not sign both
     * @param docu document to sign
     * @param user user signing
     * @return a string with signing method and current status
     * @throws NoSuchElementException when no signature is found
     */
    public String signAny( DocumentMetadata docu, User user) throws NoSuchElementException {
        Optional<Signature> target = signRepo.getSignatureByDocument_IdAndPersonsEmail(docu.getId(), user.getEmail());
        if(target.isPresent()) {
            if (!target.get().isEnabled())
                return "Not signing yet.";
            target.get().updateSigned();
            signRepo.save(target.get());
            if(docu.isCustom_workflow())
                return "email; status : " + checkAndUpdateCustomStatus(docu);
            else
                return "email; status : " + checkAndUpdateStatus(docu);
        }

        target = signRepo.findAllByDocumentIdAndDept(docu.getId(), user.getDept());
        if(target.isPresent()) {
            if (!target.get().isEnabled())
                return "Not signing yet.";
            target.get().updateSigned();
            signRepo.save(target.get());
            if(docu.isCustom_workflow())
                return "dept; status : " + checkAndUpdateCustomStatus(docu);
            else
                return "dept; status : " + checkAndUpdateStatus(docu);
        }
        return "Signature not found";
    }

    public int countByDocument(long id){
        List<Custom_Status> statuses = statusRepository.findAllByDocumentId(id);
        Set<String> count = new HashSet<>();
        for(Custom_Status c : statuses)
            count.add(c.getName());
        return count.size();
    }

    /**
     * Gets all documents an user has access to
     * @param email email of user
     * @return a list of documents the user has access to
     * @throws NoSuchElementException if user is not found
     */
    public List<DocumentMetadata> getAllMine(String email) throws NoSuchElementException{
        Optional<User> opt = userRepo.findByEmail(email);
        List<Signature> alls = new ArrayList<>(signRepo.findAllByPersonsId(opt.get().getId()));
        alls.addAll(signRepo.findAllByDept(opt.get().getDept()));
        List<DocumentMetadata> docs = new ArrayList<>();
        for(Signature s : alls){
            if(!docs.contains(s.getDocument()))
                docs.add(s.getDocument());
        }
        return docs;
    }

    public boolean makeSign(DocumentMetadata docu, User user){
        try {
            Signature s =
                    new Signature(docu, user);
            System.out.println("before save\n");
            signRepo.save(s);
            System.out.println("after save save\n");
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    /**
     * Adds another stage of approvals for a document
     * will reset status into in review for a completed document
     * @param docu document to add signatures to
     * @param name name of workflow
     * @param emails list of emails of users who will need to sign
     * @param depts list of departments who will need to sign
     * @return true if successful
     */
    public boolean addCustomStatus(DocumentMetadata docu, String name, List<String> emails, List<Dept> depts){
         docu.setCustom_workflow(true);
         docu.setStatus(Status.IN_REVIEW);
         if(docu.getStatus_index() == 0)
             docu.setStatus_index(1);
         docu.setCustom_workflow(true);
         System.out.println(docu.getMax_index() + "new max index");
         docuRepo.save(docu);
        System.out.println("docu saved");
         Custom_Status status = new Custom_Status(docu, name, docu.getMax_index());
        System.out.println("made custom status " + status.getName());
         statusRepository.save(status);

        System.out.println("Cstatus saved");
        if(!emails.isEmpty())
             for(String email : emails){
                 Optional<User> u = userRepo.findByEmail(email);
                 Signature s = new Signature(docu, u.get());
                 s.setCustomStatus(true);
                 s.setIndex(docu.getMax_index());
                 if(docu.getStatus_index() != docu.getMax_index())
                     s.setEnabled(false);

                 System.out.println("Signature made : " + s.toString());
                 signRepo.save(s);
             }
        System.out.println("made it past emails");
        if(!depts.isEmpty())
            for(Dept dept : depts){
                Signature s = new Signature(docu, dept);
                s.setCustomStatus(true);
                s.setIndex(docu.getMax_index());
                if(docu.getStatus_index() != docu.getMax_index())
                    s.setEnabled(false);

                System.out.println("Signature made : " + s.toString());
                signRepo.save(s);
            }
         return true;
    }

    /**
     * Rejects a file, resets status to rejected, and undoes all signatures associated
     * @param docu document to reject
     * @return true if successful
     */
    public boolean reject(DocumentMetadata docu){
        docu.setStatus(Status.REJECTED);
        if(docu.isCustom_workflow())
            docu.setStatus_index(1);
        docuRepo.save(docu);
        List<Signature> all = signRepo.findAllByDocumentId(docu.getId());
        for(Signature s : all) {
            s.setSigned(false);
            if(docu.isCustom_workflow()) {
                if (s.getIndex() != 1)
                    s.setEnabled(false);
                else
                    s.setEnabled(true);
            }
            signRepo.save(s);
        }
        return true;
    }

    /**
     * Reapproves a document for reexamination
     * @param docu document to reapprove
     * @return true if successful
     */
    public boolean reapprove(DocumentMetadata docu){
        docu.setStatus(Status.IN_REVIEW);
        docuRepo.save(docu);
        return true;
    }

    /**
     * Give status by document and the name
     * @param docu document
     * @param name then name
     * @return true is successful
     */
    public boolean eStatusByDocAndName(DocumentMetadata docu, String name){
        if(statusRepository.findAllByDocumentIdAndAndName(docu.getId(), name).isEmpty())
            return true;
        return false;
    }


}
