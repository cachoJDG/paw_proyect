package ar.edu.itba.paw.models;

import javax.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.UUID;



@Entity
@Table(name = "mail_verification_requests")
public class VerifyRequestModel {
    @Id
    @Column(name = "verification_code", columnDefinition = "UUID", updatable = false, nullable = false)
    private UUID requestId;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "u_id")
    private User user;

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expirationDate;

    /// TODO sacar, es solo para que compile
    @Transient
    private String expirationDateOld;

    @Deprecated
    public VerifyRequestModel(UUID requestId, User userId, String expirationDate) {
        this.requestId = requestId;
        this.user = userId;
        this.expirationDateOld = expirationDate;
    }

    public VerifyRequestModel(User userId, LocalDateTime expirationDate) {
        this.user = userId;
        this.expirationDate = expirationDate;
    }

    // Esto se deberia correr antes de guardarlo en la database
    @PrePersist
    public void generateUuid() {
        if (requestId == null) {
            requestId = UUID.randomUUID();
        }
    }

    public VerifyRequestModel(){
        // Just for Hibernate, we love you!
    }

    public UUID getRequestId() {
        return requestId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void setRequestId(UUID requestId) {
        this.requestId = requestId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof VerifyRequestModel that)) return false;
        return Objects.equals(getRequestId(), that.getRequestId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getRequestId());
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
