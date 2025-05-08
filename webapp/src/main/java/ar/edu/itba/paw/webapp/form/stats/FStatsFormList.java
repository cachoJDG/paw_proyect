package ar.edu.itba.paw.webapp.form.stats;

import ar.edu.itba.paw.models.FootballEventStat;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

public final class FStatsFormList extends StatFormList {

    @NotEmpty(message = "Debe haber al menos una estadística")
    @Valid
    private List<FStatsForm> stats = new ArrayList<>();


    public List<FStatsForm> getStats() {
        return stats;
    }
    public void setStats(List<FStatsForm> stats) {
        this.stats = stats;
    }

    public FStatsFormList() {
        super();
    }









}
