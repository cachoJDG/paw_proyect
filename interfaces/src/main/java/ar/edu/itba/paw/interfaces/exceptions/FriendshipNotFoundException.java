package ar.edu.itba.paw.interfaces.exceptions;

import ar.edu.itba.paw.models.User;

import java.util.UUID;

public class FriendshipNotFoundException extends RuntimeException {

    private final UUID sender;
    private final UUID receiver;

    private final long friendshipId;

    //TODO check if null is ok
    public FriendshipNotFoundException(UUID sender, UUID receiver) {
        super();
        this.sender = sender;
        this.receiver = receiver;
        this.friendshipId = -1;
    }

    public FriendshipNotFoundException(long friendshipId){
        super();
        this.friendshipId = friendshipId;
        this.sender = null;
        this.receiver = null;
    }



    public UUID getSender() {
        return sender;
    }

    public UUID getReceiver() {
        return receiver;
    }
}
