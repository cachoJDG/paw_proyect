package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;



@Entity
@Table(name = "mail_verification_requests")
public class VerifyRequestModel {
    @Id
    @Column(name = "verification_code", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID requestId;

    @Column(name = "u_id", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID userId;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expirationDate;

    /// TODO sacar, es solo para que compile
    private String expirationDateOld;

    @Deprecated
    public VerifyRequestModel(UUID requestId, UUID userId, String expirationDate) {
        this.requestId = requestId;
        this.userId = userId;
        this.expirationDateOld = expirationDate;
    }

    public VerifyRequestModel(UUID userId, LocalDateTime expirationDate) {
        this.userId = userId;
        this.expirationDate = expirationDate;
    }

    // Esto se deberia correr antes de guardarlo en la database
    @PrePersist
    public void generateUuid() {
        if (requestId == null) {
            requestId = UUID.randomUUID();
        }
    }

    VerifyRequestModel(){
        // Just for Hibernate, we love you!
    }

    public UUID getRequestId() {
        return requestId;
    }

    public UUID getUserId() {
        return userId;
    }

    @Deprecated
    public String getExpirationDate() {
        return expirationDateOld;
    }

    public LocalDateTime getExpirationDateTime() {
        return expirationDate;
    }
    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    public boolean isExpired(){
        return LocalDateTime.now().isAfter(expirationDate);
    }


//    public boolean isExpired() {
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
//        LocalDateTime expirationDateOld = LocalDateTime.parse(getExpirationDate(), formatter);
//        return LocalDateTime.now().isAfter(expirationDate);
//    }
}
