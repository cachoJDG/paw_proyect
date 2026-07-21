package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class EventAlreadyFinished extends BadRequestException {
    public EventAlreadyFinished(String message) {
        super(message);
    }
}
