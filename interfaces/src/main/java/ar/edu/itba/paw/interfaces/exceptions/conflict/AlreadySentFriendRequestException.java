package ar.edu.itba.paw.interfaces.exceptions.conflict;

import java.util.UUID;

public class AlreadySentFriendRequestException extends ConflictException {
  private static final String DEFAULT_MESSAGE = "A friend request has already been sent to this user";

  private final UUID senderId;
  private final UUID receiverId;

  public AlreadySentFriendRequestException(UUID senderId, UUID receiverId) {
    super(DEFAULT_MESSAGE);
    this.senderId = senderId;
    this.receiverId = receiverId;
  }

  public UUID getSenderId() {
    return senderId;
  }

  public UUID getReceiverId() {
    return receiverId;
  }
}