package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class UserNotFoundException extends NotFoundException {
  public UserNotFoundException(String message) {
    super(message);
  }
  public UserNotFoundException() {
    super("exception.user.NotFound");
  }
}
