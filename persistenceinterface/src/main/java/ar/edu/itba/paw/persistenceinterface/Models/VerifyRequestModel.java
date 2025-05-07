package ar.edu.itba.paw.persistenceinterface.Models;

import java.util.UUID;



/// TODO preguntar si esto tiene que estar aca. lo puse en persistenceInterface
/// xq solo quiero que los services y el dao usen este modelo. no quiero que webapp lo acceda
/// pero no se si se hace asi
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
}
