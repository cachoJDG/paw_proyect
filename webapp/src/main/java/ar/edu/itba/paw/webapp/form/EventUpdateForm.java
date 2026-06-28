package ar.edu.itba.paw.webapp.form;

public class EventUpdateForm extends EventsCreateForm{
    private boolean hasFinished;


    public boolean isHasFinished() {
        return hasFinished;
    }

    public void setHasFinished(boolean hasFinished) {
        this.hasFinished = hasFinished;
    }
}
