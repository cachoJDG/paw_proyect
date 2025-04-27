package ar.edu.itba.paw.models;
import java.util.List;

public class SessionWithEvents extends SessionDetails {
    private List<Events> events;

    // Constructor que recibe un SessionDetails y una lista de eventos
    public SessionWithEvents(Session session, User creator ,List<Events> events) {
        super(session, creator);
        this.events = events;
    }

    public List<Events> getEvents() {
        return events;
    }

    public void setEvents(List<Events> events) {
        this.events = events;
    }
}