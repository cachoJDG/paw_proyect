package ar.edu.itba.paw.webapp.form.user;

import ar.edu.itba.paw.models.TeamsByUUID;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class SaveTeamsForm {

    @NotEmpty
    private List<@NotNull UUID> team1 = new ArrayList<>();

    @NotEmpty
    private List<@NotNull UUID> team2 = new ArrayList<>();

    @NotEmpty
    private List<@NotNull UUID> unasigned = new ArrayList<>();

    public List<UUID> getUnasigned() {
        return unasigned;
    }

    public void setUnasigned(List<UUID> unasigned) {
        this.unasigned = unasigned;
    }

    public List<UUID> getTeam2() {
        return team2;
    }

    public void setTeam2(List<UUID> team2) {
        this.team2 = team2;
    }

    public List<UUID> getTeam1() {
        return team1;
    }

    public void setTeam1(List<UUID> team1) {
        this.team1 = team1;
    }


    public Map<Integer,List<UUID>> toMap() {
        return Map.of(
                0, unasigned,
                1, team1,
                2, team2
        );
    }
}
