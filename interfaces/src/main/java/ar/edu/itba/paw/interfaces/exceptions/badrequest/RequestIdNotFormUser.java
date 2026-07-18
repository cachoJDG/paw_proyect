package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class RequestIdNotFormUser extends BadRequestException {
    private final static String DEFAULT_MESSAGE = "exception.request.id.not.from.user";

    public RequestIdNotFormUser() {
        super(DEFAULT_MESSAGE);
    }

    public RequestIdNotFormUser(String message) {
        super(message);
    }
}
