package ar.edu.itba.paw.interfaces.exceptions.forbidden;

public class AddOthersToEventException extends ForbiddenException{

    private static final String DEFAULT_MESSAGE = "exception.add.others.to.event";

    public AddOthersToEventException() {
        super(DEFAULT_MESSAGE);
    }


    public AddOthersToEventException(String message) {
        super(message);
    }
}
