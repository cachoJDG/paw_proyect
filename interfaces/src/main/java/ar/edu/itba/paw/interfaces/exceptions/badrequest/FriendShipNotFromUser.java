package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class FriendShipNotFromUser extends BadRequestException {
    private static final String DEFAULT_MESSAGE = "exception.friend.notYourFriendship";

    public FriendShipNotFromUser() {
        super(DEFAULT_MESSAGE);
    }

    public FriendShipNotFromUser(String message) {
        super(message);
    }
}
