package ar.edu.itba.paw.interfaces.exceptions.conflict;

public class ParticipantLimitExceededException extends ConflictException {
    public ParticipantLimitExceededException(String msg) {
        super(msg);
    }
}