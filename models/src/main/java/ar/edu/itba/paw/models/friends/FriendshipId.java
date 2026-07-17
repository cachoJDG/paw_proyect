package ar.edu.itba.paw.models.friends;

import ar.edu.itba.paw.models.User;

import java.io.Serializable;
import java.util.Objects;

public class FriendshipId implements Serializable {
    private User sender;
    private User receiver;

    public FriendshipId() {
    }

    public FriendshipId(User sender, User receiver) {
        this.sender = sender;
        this.receiver = receiver;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof FriendshipId that))
            return false;
        return Objects.equals(sender, that.sender) &&
                Objects.equals(receiver, that.receiver);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sender, receiver);
    }
}
