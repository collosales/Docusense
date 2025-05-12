package com.doc.docusense.commons;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class Signature {

    @Id
    private long id;

    @OneToOne(targetEntity = DocumentMetadata.class)
    private long documentId;

    @OneToOne(targetEntity = Person.class)
    private long personsId;

    public Signature(long documentId, long personsId) {
        this.documentId = documentId;
        this.personsId = personsId;
    }

    public Signature() {

    }
}
