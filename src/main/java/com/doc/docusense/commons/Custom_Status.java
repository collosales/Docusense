package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "SIGNATURE")
@Data
@Getter
@Setter
public class Custom_Status {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private long id;

    @ManyToOne
    @JoinColumn(name = "document_id", referencedColumnName = "id")
    private DocumentMetadata document;

    @Column(name = "name")
    private String name;

    @Column(name = "index", nullable = false)
    private long index;

    public Custom_Status(DocumentMetadata docu, String name, long index){
        this.name = name;
        this.document = docu;
        this.index = index;
    }

    public Custom_Status() {

    }
}
