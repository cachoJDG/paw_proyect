package ar.edu.itba.paw.interfaces.exceptions.conflict;

import java.util.UUID;

public class ReceiverIsGuestException extends ConflictException {
  private final String email;
  private final UUID sender;


  public ReceiverIsGuestException(String email, UUID sender) {
    super("Reciever with email " + email + " is a guest and cannot receive friend requests");
    this.email = email;
    this.sender = sender;
  }

  public String getEmail() {
    return email;
  }

  public UUID getSenderId() {
    return sender;
  }
}
