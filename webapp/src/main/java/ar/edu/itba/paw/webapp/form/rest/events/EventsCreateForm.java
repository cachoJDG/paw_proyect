package ar.edu.itba.paw.webapp.form.rest.events;

import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class EventsCreateForm {

    @NotEmpty(message = "{eventCreateForm.location.notEmpty}")
    private String location;

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @NotNull(message = "{eventCreateForm.scheduledAt.notNull}")
    private LocalDateTime scheduledAt;


    @Min(value = 2, message = "{eventCreateForm.maxParticipants.min}")
    private int maxParticipants;

    @Min(value = 1, message = "{eventCreateForm.sessionId.min}")
    private long sessionId;

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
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