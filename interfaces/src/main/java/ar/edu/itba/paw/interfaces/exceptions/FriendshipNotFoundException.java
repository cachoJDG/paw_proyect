package ar.edu.itba.paw.interfaces.exceptions;

import ar.edu.itba.paw.models.User;

public class FriendshipNotFoundException extends RuntimeException {

    private final User sender;
    private final User receiver;

    public FriendshipNotFoundException(User sender, User receiver) {
        super();
        this.sender = sender;
        this.receiver = receiver;
    }

    public User getSender() {
        return sender;
    }

    public User getReceiver() {
        return receiver;
    }
}
