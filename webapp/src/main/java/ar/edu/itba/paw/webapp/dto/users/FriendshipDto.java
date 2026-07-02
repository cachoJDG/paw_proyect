package ar.edu.itba.paw.webapp.dto.users;



import ar.edu.itba.paw.models.friends.Friendship;
import ar.edu.itba.paw.models.friends.FriendshipStatus;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Function;

public class FriendshipDto {
    private UUID senderId;
    private UUID receiverId;
    private long id;
    private FriendshipStatus status;

    private Map<String, URI> links = new HashMap<>();

    public FriendshipDto(){

    }

    public static Function<Friendship, FriendshipDto> mapper(final UriInfo uriInfo) {
        return friendship -> fromFriendship(friendship,uriInfo);
    }

    public static FriendshipDto fromFriendship(Friendship friendship, UriInfo uriInfo) {
        FriendshipDto friendshipDto = new FriendshipDto();
        friendshipDto.id = friendship.getId();
        friendshipDto.receiverId = friendship.getFriend().getuId();
        friendshipDto.senderId = friendship.getUser().getuId();
        friendshipDto.status = friendship.getStatus();
        friendshipDto.getLinks().put("self", UserUriUtils.getFriendRequestsUri(uriInfo, friendship.getId()));
        friendshipDto.getLinks().put("sender", UserUriUtils.getUserUri(uriInfo, friendship.getUser().getuId()));
        friendshipDto.getLinks().put("receiver", UserUriUtils.getUserUri(uriInfo, friendship.getFriend().getuId()));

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

    public Map<String, URI> getLinks() {
        return links;
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof FriendshipDto that)) return false;
        return getId() == that.getId() && Objects.equals(getSenderId(), that.getSenderId()) && Objects.equals(getReceiverId(), that.getReceiverId()) && getStatus() == that.getStatus() && Objects.equals(getLinks(), that.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSenderId(), getReceiverId(), getId(), getStatus(), getLinks());
    }
}
