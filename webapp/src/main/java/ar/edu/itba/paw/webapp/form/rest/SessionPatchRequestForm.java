package ar.edu.itba.paw.webapp.form.rest;

import ar.edu.itba.paw.models.session.ParticipationStatus;
import ar.edu.itba.paw.webapp.form.annotations.ParticipationStatusConstraint;

public class SessionPatchRequestForm {

    @ParticipationStatusConstraint
    private String status;

    public SessionPatchRequestForm () {
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

}
