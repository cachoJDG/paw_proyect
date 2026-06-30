package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class EventStatsAlreadyUploadedException extends ConflictException {
    public EventStatsAlreadyUploadedException(String message) {
        super(message);
    }
}
