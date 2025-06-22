package com.docusense.ai_microservice.common;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@Data
@Getter
@Setter
@Table(name = "DOCUDATA")
public class DocumentData {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "docuId", nullable = false, unique = true)
    private long docuId;

    @Column(name = "path", nullable = false, unique = true)
    private String path;

    @Column(name = "summary")
    private String summary;

    @Column(name = "type")
    private String type;

    // Default constructor for DocumentData with docuId and Path
    public DocumentData(long docuId, String path) {
        this.docuId = docuId;
        this.path = path;
    }

    // Empty constructor
    public DocumentData() {

    }
}
