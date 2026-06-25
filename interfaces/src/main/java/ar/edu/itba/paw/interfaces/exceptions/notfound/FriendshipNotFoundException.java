package ar.edu.itba.paw.interfaces.exceptions.notfound;

import java.util.UUID;

public class FriendshipNotFoundException extends NotFoundException {

    private static final String DEFAULT_MESSAGE = "No friendships found between these users";

    private final UUID sender;
    private final UUID receiver;

    private final long friendshipId;

    //TODO check if null is ok
    public FriendshipNotFoundException(UUID sender, UUID receiver) {
        super(DEFAULT_MESSAGE);
        this.sender = sender;
        this.receiver = receiver;
        this.friendshipId = -1;
    }

    public FriendshipNotFoundException(long friendshipId){
        super(DEFAULT_MESSAGE);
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
