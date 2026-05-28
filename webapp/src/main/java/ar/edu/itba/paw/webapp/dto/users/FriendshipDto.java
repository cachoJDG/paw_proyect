package ar.edu.itba.paw.webapp.dto.users;



import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;

import javax.ws.rs.core.UriInfo;
import java.util.UUID;
import java.util.function.Function;

public class FriendshipDto {
    private UUID senderId;
    private UUID receiverId;
    private long id;
    private FriendshipStatus status;

    public FriendshipDto(){

    }

    public static Function<Friendship, FriendshipDto> mapper(final UriInfo uriInfo) {
        return friendship -> fromFriendship(friendship,uriInfo);
    }

    private static FriendshipDto fromFriendship(Friendship friendship, UriInfo uriInfo) {
        FriendshipDto friendshipDto = new FriendshipDto();
        friendshipDto.id = friendship.getId();
        friendshipDto.receiverId = friendship.getFriend().getuId();
        friendshipDto.senderId = friendship.getUser().getuId();
        friendshipDto.status = friendship.getStatus();

        return friendshipDto;
    }

    public UUID getSenderId() {
        return senderId;
    }

    public void setSenderId(UUID senderId) {
        this.senderId = senderId;
    }

    public UUID getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(UUID receiverId) {
        this.receiverId = receiverId;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public FriendshipStatus getStatus() {
        return status;
    }

    public void setStatus(FriendshipStatus status) {
        this.status = status;
    }
}
