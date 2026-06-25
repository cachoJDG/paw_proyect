package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class RequestAlreadyExistsException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "A request for this session already exists";

    public RequestAlreadyExistsException() {
        super(DEFAULT_MESSAGE);
    }

    public RequestAlreadyExistsException(String message) {
        super(message);
    }
}
