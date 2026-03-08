package ar.edu.itba.paw.interfaces.exceptions;

public class RequestAlreadyExistsException extends RuntimeException {
    private static final String DEFAULT_MESSAGE = "A request for this session already exists";

    public RequestAlreadyExistsException() {
        super(DEFAULT_MESSAGE);
    }

    public RequestAlreadyExistsException(String message) {
        super(message);
    }
}
