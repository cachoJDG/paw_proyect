package ar.edu.itba.paw.models.event;

import ar.edu.itba.paw.models.User;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;


/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
@Embeddable
public class EventStatId implements Serializable {

    // 2) Cada campo pasa a ser el tipo de la PK real,
    //    no la entidad entera. Asegúrate de importar java.util.UUID
    @Column(name = "ev_id", nullable = false)
    private Long evId;

    @Column(name = "u_id", nullable = false)
    private UUID userId;

    public EventStatId() {}

    // 4) Constructor de conveniencia con valores de PK
    public EventStatId(Long evId, UUID userId) {
        this.evId   = evId;
        this.userId = userId;
    }

    // 5) Getters y setters sobre los dos campos
    public Long getEvId() {
        return evId;
    }
    public void setEvId(Long evId) {
        this.evId = evId;
    }
    public UUID getUserId() {
        return userId;
    }
    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    // 6) equals() y hashCode() pueden quedar igual, usando evId y userId
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EventStatId)) return false;
        EventStatId that = (EventStatId) o;
        return Objects.equals(evId, that.evId) &&
                Objects.equals(userId, that.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(evId, userId);
    }
}
