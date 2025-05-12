package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;

public class SessionDetails {

    private Session session;
    private User creator;

    public SessionDetails(Session session, User creator) {
        this.session = session;
        this.creator = creator;
    }
    public Session getSession() {
        return session;
    }
    public User getCreator() {
        return creator;
    }
    public void setSession(Session session) {
        this.session = session;
    }
    public void setCreator(User creator) {
        this.creator = creator;
    }

}
