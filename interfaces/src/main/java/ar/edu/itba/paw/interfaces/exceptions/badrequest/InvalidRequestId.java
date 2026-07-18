package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class InvalidRequestId extends BadRequestException {
    private static final String DEFAULT_MESSAGE = "exception.invalid.request.id";

    public InvalidRequestId() {
        super(DEFAULT_MESSAGE);
    }

    public InvalidRequestId(String message) {
        super(message);
    }
}
