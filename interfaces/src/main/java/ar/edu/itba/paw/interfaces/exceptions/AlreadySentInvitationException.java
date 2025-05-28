package ar.edu.itba.paw.interfaces.exceptions;

import java.util.UUID;

public class AlreadySentInvitationException extends RuntimeException {

  private final UUID senderId;
  private final UUID receiverId;

  public AlreadySentInvitationException(UUID senderId, UUID receiverId) {
    super();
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