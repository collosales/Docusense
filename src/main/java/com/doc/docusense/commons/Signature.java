package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Data
@Table(name = "SIGNATURE")
@Getter
@Setter
@DiscriminatorValue("SIGNATURE")
public class Signature {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private long id;


    @OneToOne(targetEntity = DocumentMetadata.class)
    private long documentId;

    @OneToOne(targetEntity = User.class)
    private long personsId;


    @Column(name = "dept", nullable = false)
    private Dept dept;


    @Column(name = "isSigned")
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
