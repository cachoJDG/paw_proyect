package ar.edu.itba.paw.webapp.form;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.sql.Timestamp;

public class EventsCreateForm {

    private String location;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime scheduledAt;

    private int max_participants;

    private long sessionId;

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Timestamp getScheduledAtAsTimestamp() {
        if (scheduledAt == null) {
            return null;
        }
        return Timestamp.valueOf(scheduledAt);
    }

    public void setScheduledAtFromTimestamp(Timestamp timestamp) {
        if (timestamp != null) {
            this.scheduledAt = timestamp.toLocalDateTime();
        }
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getMax_participants() {
        return max_participants;
    }

    public void setMax_participants(int max_participants) {
        this.max_participants = max_participants;
    }

    public long getSessionId() {
        return sessionId;
    }

    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;
    }
}