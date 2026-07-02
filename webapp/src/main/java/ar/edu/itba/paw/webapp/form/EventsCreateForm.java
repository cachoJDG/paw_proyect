package ar.edu.itba.paw.webapp.form;

import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.sql.Timestamp;

public class EventsCreateForm {

    @NotEmpty
    private String location;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @NotNull
    private LocalDateTime scheduledAt;


    @Min(2)
    private int maxParticipants;

    @Min(1)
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

    public int getMaxParticipants() {
        return maxParticipants;
    }

    public void setMaxParticipants(int maxParticipants) {
        this.maxParticipants = maxParticipants;
    }

    public long getSessionId() {
        return sessionId;
    }

    public void setSessionId(long sessionId) {
        this.sessionId = sessionId;
    }
}