package ar.edu.itba.paw.webapp.form.rest;

import ar.edu.itba.paw.webapp.form.annotations.ParticipationStatusConstraint;

public class SessionManagementForm {

    @ParticipationStatusConstraint
    private String status;

    public SessionManagementForm() {
    }

    public String getStatus() {
        return status;
    }
    public void setStatus(String status) {
        this.status = status;
    }

}
