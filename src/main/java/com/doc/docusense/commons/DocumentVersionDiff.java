package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_version_diffs")
@Getter
@Setter
@Data
public class DocumentVersionDiff {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_version_id")
    private DocumentVersion fromVersion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_version_id")
    private DocumentVersion toVersion;

    @Column(name = "diff_type")
    @Enumerated(EnumType.STRING)
    private DiffType diffType;

    @Column(name = "changes_summary", length = 2000)
    private String changesSummary;

    @Column(name = "lines_added")
    private Integer linesAdded;

    @Column(name = "lines_removed")
    private Integer linesRemoved;

    @Column(name = "lines_modified")
    private Integer linesModified;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Empty constructor
    public DocumentVersionDiff() {}
}