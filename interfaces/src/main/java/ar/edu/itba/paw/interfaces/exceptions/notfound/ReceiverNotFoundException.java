package ar.edu.itba.paw.interfaces.exceptions.notfound;

import java.util.UUID;

public class ReceiverNotFoundException extends NotFoundException {

    private final String email;
    private final UUID sender;

    public ReceiverNotFoundException(String email, UUID sender) {
        super("User with email " + email + " does not exist");
        this.email = email;
        this.sender = sender;
    }

    public String getEmail() {
        return email;
    }

    public UUID getSenderId() {
        return sender;
    }
}