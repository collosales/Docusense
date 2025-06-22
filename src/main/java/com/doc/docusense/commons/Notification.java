package com.doc.docusense.commons;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Data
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
    @JoinColumn(name = "recipient_id", referencedColumnName = "id", nullable = false)  // Foreign key
    private User recipient;

    @Column(name = "message", nullable = false, length = 500)
    private String message;

    @Column(name = "isRead", nullable = false)
    private boolean isRead;

    @Column(name = "notified_at", nullable = false)   // actual time when user is notified
    private LocalDateTime notified_at;

    @ManyToOne
    @JoinColumn(name = "document_id", referencedColumnName = "id")
    private DocumentMetadata document;

    @ManyToOne
    @JoinColumn(name = "signature_id", referencedColumnName = "id")
    private Signature signature;


    // Default Constructor - notification unread, time = now
    public Notification(User recipient, String message, DocumentMetadata document, Signature signature) {
        this.recipient = recipient;
        this.message = message;
        this.document = document;
        this.signature = signature;
        this.isRead = false;
        this.notified_at = LocalDateTime.now();
    }

    /**
     * String converting method
     * @return string representation of Notification
     */
    @Override
    public String toString() {
        return "Notification{" +
                "id=" + id +
                ", recipient=" + (recipient != null ? recipient.getEmail() : "null") +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                ", notified_at=" + notified_at +
                ", documentId='" + (document != null ? document.getId() : "none") +
                ", signatureId='" + (signature != null ? signature.getId() : "none") +
                '}';
    }

    /**
     * Equals method
     * @return boolean representing whether Notfications are equal
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Notification that)) return false;
        return Objects.equals(id, that.id);
    }

    /**
     * Hashcode method
     * @return integer representing hashcode for Notification
     */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    /**
     * Getter for if the notification is read
     * @return boolean which is true if notification is read
     */
    public boolean getisRead() {
        return isRead;
    }
}
