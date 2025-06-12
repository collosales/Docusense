package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "docudata") // Use lowercase table name
@Getter
@Setter
@Data
@DiscriminatorValue("DOCUDATA")
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long id;

    @Column(name = "filename")
    private String filename;

    @Column(name = "summary")
    private String summary;

    @Column(name = "type")
    private String type;

    @Column(name = "docuId", uni)
    private long docuId;


    public DocumentData(){}

    public DocumentData(String filename, long id) {
        this.filename = filename;
        this.docuId = id;
    }

}