package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "SIGNATURE")
@Data
@Getter
@Setter
@NoArgsConstructor
public class Signature {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private long id;

    @ManyToOne
    @JoinColumn(name = "document_id", referencedColumnName = "id", nullable = false)
    private DocumentMetadata document;

    @ManyToOne
    @JoinColumn(name = "persons_id", referencedColumnName = "id")
    private User persons;

    @Enumerated(EnumType.ORDINAL)
    @Column(name = "dept")
    private Dept dept;

    @Column(name = "isSigned")
    private boolean isSigned;

    @Column(name = "index")
    private long index;

    @Column(name = "isCustomStatus")
    private boolean isCustomStatus;

    @Column(name = "enabled")
    private boolean enabled;

    // Constructor for signature with document, user and department
    public Signature(DocumentMetadata document, User persons, Dept dept) {
        this.document = document;
        this.persons = persons;
        this.dept = dept;
        this.isSigned = false;
        this.isCustomStatus = false;
        this.enabled = true;
    }

    // Constructor for signature with document and user
    public Signature(DocumentMetadata document, User persons) {
        this.document = document;
        this.persons = persons;
        this.isSigned = false;
        this.isCustomStatus = false;
        this.enabled = true;
    }

    // Constructor for signature with document and department
    public Signature(DocumentMetadata document, Dept dept) {
        this.document = document;
        this.dept = dept;
        this.isSigned = false;
        this.isCustomStatus = false;
        this.enabled = true;
    }

    /**
     * Updated signed from true/false to true
     * @return boolean which is true
     */
    public boolean updateSigned() {
        this.isSigned = true;
        return isSigned;
    }
}
