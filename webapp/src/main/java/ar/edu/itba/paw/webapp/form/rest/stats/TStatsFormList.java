package ar.edu.itba.paw.webapp.form.rest.stats;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;

public final class TStatsFormList extends StatFormList{

    public List<TStatsForm> getStats() {
        return stats;
    }

    public void setStats(List<TStatsForm> stats) {
        this.stats = stats;
    }

    @NotEmpty(message = "{statFormList.stats.notEmpty}")
    @Valid
    private List<TStatsForm> stats = new ArrayList<>();

    public TStatsFormList(){
        super();
    }

}
