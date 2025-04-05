package ar.edu.itba.paw.webapp.form;

import org.springframework.format.annotation.DateTimeFormat;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.sql.Timestamp;

public class EventsCreateForm {
    @Size(min = 1, max = 50, message = "La ubicación debe tener entre 1 y 50 caracteres")
    private String location;

    @NotNull(message = "La fecha del evento es obligatoria")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime scheduledAt;

    @Min(value = 1, message = "El número mínimo de participantes es 1")
    @Max(value = 20, message = "El número máximo de participantes es 20")
    private int max_participants;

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
}