package ar.edu.itba.paw.models;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;




public class VerifyRequestModel {
    private final UUID requestId;
    private final UUID userId;
    private final String expirationDate;


    public VerifyRequestModel(UUID requestId, UUID userId, String expirationDate) {
        this.requestId = requestId;
        this.userId = userId;
        this.expirationDate = expirationDate;
    }

    public UUID getRequestId() {
        return requestId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getExpirationDate() {
        return expirationDate;
    }
    public boolean isExpired() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS");
        LocalDateTime expirationDate = LocalDateTime.parse(getExpirationDate(), formatter);
        return LocalDateTime.now().isAfter(expirationDate);
    }
}
