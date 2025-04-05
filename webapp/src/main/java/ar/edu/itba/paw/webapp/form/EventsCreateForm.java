package ar.edu.itba.paw.webapp.form;

import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.sql.Timestamp;

public class EventsCreateForm {
    @Size(min = 1, max = 50)
    private String location;
    @Size(min = 1, max = 50)
    private LocalDateTime scheduledAt;
    @Size(min = 1, max = 20)
    private int max_participants;

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Timestamp getScheduledAtAsTimestamp() {
        return Timestamp.valueOf(scheduledAt);
    }

    public void setScheduledAtFromTimestamp(Timestamp timestamp) {
        this.scheduledAt = timestamp.toLocalDateTime();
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
}