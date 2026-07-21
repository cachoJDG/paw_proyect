package ar.edu.itba.paw.interfaces.exceptions.notfound;

public class UserNotFoundException extends NotFoundException {
  private static final String DEFAULT_MESSAGE = "exception.user.NotFound";

  public UserNotFoundException(String message) {
    super(message);
  }

  public UserNotFoundException() {
    super(DEFAULT_MESSAGE);
  }
}
