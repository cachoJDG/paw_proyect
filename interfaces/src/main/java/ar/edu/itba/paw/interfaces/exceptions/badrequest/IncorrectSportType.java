package ar.edu.itba.paw.interfaces.exceptions.badrequest;

public class IncorrectSportType extends BadRequestException {

    private static final String DEFAULT_MESSAGE = "exception.incorrect.sport.type";

    public IncorrectSportType() {
        super(DEFAULT_MESSAGE);
    }

    public IncorrectSportType(String message) {
        super(message);
    }
}
