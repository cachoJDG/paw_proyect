package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class RequestAlreadyExistsException extends ConflictException {
    private static final String DEFAULT_MESSAGE = "exception.request.AlreadyExists";

    public RequestAlreadyExistsException() {
        super(DEFAULT_MESSAGE);
    }

    public RequestAlreadyExistsException(String message) {
        super(message);
    }
}
