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

    @Enumerated(EnumType.STRING)
    @Column(name = "dept")
    private Dept dept;

    @Column(name = "isSigned")
    private boolean isSigned = false;

    public Signature(DocumentMetadata document, User persons, Dept dept) {
        this.document = document;
        this.persons = persons;
        this.dept = dept;
        this.isSigned = false;
    }

    public Signature(DocumentMetadata document, User persons) {
        this.document = document;
        this.persons = persons;
        this.isSigned = false;
    }

    public Signature(DocumentMetadata document, Dept dept) {
        this.document = document;
        this.dept = dept;
        this.isSigned = false;
    }


    public boolean updateSigned() {
        this.isSigned = true;
        return isSigned;
    }
}
