package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class UserAlreadyVerifiedException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "exception.user.already.verified";

    public UserAlreadyVerifiedException() {
        super(DEFAULT_MESSAGE);
    }

    public UserAlreadyVerifiedException(String message) {
        super(message);
    }
}
