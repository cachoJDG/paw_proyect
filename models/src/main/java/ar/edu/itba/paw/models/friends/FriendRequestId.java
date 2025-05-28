package ar.edu.itba.paw.models.friends;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class FriendRequestId implements Serializable {
    private UUID sender;
    private UUID receiver;

    public FriendRequestId() {}

    public FriendRequestId(UUID sender, UUID receiver) {
        this.sender = sender;
        this.receiver = receiver;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FriendRequestId)) return false;
        FriendRequestId that = (FriendRequestId) o;
        return Objects.equals(sender, that.sender) &&
                Objects.equals(receiver, that.receiver);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sender, receiver);
    }
}
