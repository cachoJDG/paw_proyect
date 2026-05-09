package ar.edu.itba.paw.webapp.form.rest;

import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.webapp.form.annotations.ParticipationStatusConstraint;

public class SessionPatchRequestForm {

    @ParticipationStatusConstraint
    private ParticipationStatus status;

    public SessionPatchRequestForm () {
    }

    public ParticipationStatus getStatus() {
        return status;
    }
    public void setStatus(ParticipationStatus status) {
        this.status = status;
    }

}
