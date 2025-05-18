package ar.edu.itba.paw.models.session;


import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/// [Baeldung composite keys guide](https://www.baeldung.com/jpa-composite-primary-keys)
public class SessionStatsId implements Serializable {
    private long sId;
    private UUID uId;
    SessionStatsId() {}
    public SessionStatsId(final long sId, final UUID uId) {
        this.sId = sId;
        this.uId = uId;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SessionStatsId that)) return false;
        return getsId() == that.getsId() && getuId() == that.getuId();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getsId(), getuId());
    }

    public UUID getuId() {
        return uId;
    }
    public void setuId(UUID uId) {
        this.uId = uId;
    }
    public long getsId() {
        return sId;
    }
    public void setsId(long sId) {
        this.sId = sId;
    }
}
