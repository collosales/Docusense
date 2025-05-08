package com.doc.docusense;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class Signature {

    @Id
    private long id;

    @OneToOne(targetEntity = FileMetadataResponse.class)
    private long documentId;

    @OneToOne(targetEntity = Person.class)
    private long personsId;

    private Dept dept;

    private boolean isSigned;
    public Signature(long documentId, long personsId) {
        this.documentId = documentId;
        this.personsId = personsId;
        this.isSigned = false;
    }

    public Signature(long documentId, Dept dept) {
        this.documentId = documentId;
        this.dept = dept;
        this.isSigned = false;
    }

    public Signature() {

    }

    public boolean updateSigned() {
        this.isSigned = true;
        return isSigned;
    }
}
