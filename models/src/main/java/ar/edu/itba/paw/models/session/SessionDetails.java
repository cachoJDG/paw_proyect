package ar.edu.itba.paw.models.session;

import ar.edu.itba.paw.models.User;

public class SessionDetails {

    private final Session session;
    private final User creator;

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


}
