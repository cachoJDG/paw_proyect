package ar.edu.itba.paw.webapp.form;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

public class FStatsFormList {

    @NotEmpty(message = "Debe haber al menos una estadística")
    @Valid
    private List<FStatsForm> stats = new ArrayList<>();


    @Min(0)
    @Max(2)
    private Integer winTeam;

    public List<FStatsForm> getStats() {
        return stats;
    }
    public void setStats(List<FStatsForm> stats) {
        this.stats = stats;
    }

    public Integer getWinTeam() {
        return winTeam;
    }
    public void setWinTeam(Integer winTeam) {
        this.winTeam = winTeam;
    }




}
