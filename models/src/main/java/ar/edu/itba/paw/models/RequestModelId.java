package ar.edu.itba.paw.models;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class RequestModelId implements Serializable {

    private long sId;
    private UUID uId;

    public RequestModelId() {
    }

    public RequestModelId(long sId, UUID uId) {
        this.sId = sId;
        this.uId = uId;
    }

    public long getsId() {
        return sId;
    }

    public void setsId(long sId) {
        this.sId = sId;
    }

    public UUID getuId() {
        return uId;
    }

    public void setuId(UUID uId) {
        this.uId = uId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RequestModelId that)) return false;
        return sId == that.sId && Objects.equals(uId, that.uId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sId, uId);
    }
}