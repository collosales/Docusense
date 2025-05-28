package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Getter
@Setter
@NoArgsConstructor @AllArgsConstructor
@Table(name = "NOTIFICATIONS")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "recipient_id", nullable = false)  // Foreign key
    private User recipient;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "isRead", nullable = false)
    private boolean isRead;

    @Column(name = "notified_at", nullable = false)   // actual time when user is notified
    private LocalDateTime notified_at;

    @ManyToOne
    @JoinColumn(name = "document_id")   // Foreign key - nullable?
    private DocumentMetadata document;


    // Default Constructor - notification unread, time = now
    public Notification(User recipient, String message, DocumentMetadata document) {
        this.recipient = recipient;
        this.message = message;
        this.document = document;
        this.isRead = false;
        this.notified_at = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", recipient=" + (recipient != null ? recipient.getEmail() : "null") +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                ", notified_at=" + notified_at +
                ", documentId='" + (document != null ? document.getId() : "none") +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
