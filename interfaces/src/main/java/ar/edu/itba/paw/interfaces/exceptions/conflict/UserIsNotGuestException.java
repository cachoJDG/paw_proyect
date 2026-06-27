package ar.edu.itba.paw.interfaces.exceptions.conflict;

import java.util.UUID;

public class UserIsNotGuestException extends ConflictException {

    private final UUID userId;

    public UserIsNotGuestException(UUID userId) {
        super("User with id " + userId + " is not a guest");
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
