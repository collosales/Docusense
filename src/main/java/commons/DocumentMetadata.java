package commons;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

import java.time.LocalDateTime;

@Entity
public class DocumentMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Getter
    @Setter
    private long id;
    @Getter
    @CreationTimestamp
    private LocalDateTime createdAt;
    @Getter
    @UpdateTimestamp
    private LocalDateTime updatedAt;
    @Getter
    @Setter
    private String filename;
    @Getter
    @Setter
    private String mimeType;
    @Getter
    @Setter
    private String extension;
    @Getter
    @Setter
    private long size;
    @Getter
    @Setter
    private String path;

    public DocumentMetadata(){}

    public DocumentMetadata(String filename, String mimeType, String extension,
                            long size, String path) {
        this.filename = filename;
        this.mimeType = mimeType;
        this.extension = extension;
        this.size = size;
        this.path = path;
    }

    @Override
    public boolean equals(Object obj) {
        return EqualsBuilder.reflectionEquals(this, obj);
    }

    @Override
    public int hashCode() {
        return HashCodeBuilder.reflectionHashCode(this);
    }

    @Override
    public String toString() {
        return "The Metadata of the file is given by the " +
                "id: " + id + '\'' +
                ", filename: '" + filename + '\'' +
                ", mimeType: '" + mimeType + '\'' +
                ", extension: '" + extension + '\'' +
                ", size: " + size +
                "and path: '" + path + '\'';
    }
}

