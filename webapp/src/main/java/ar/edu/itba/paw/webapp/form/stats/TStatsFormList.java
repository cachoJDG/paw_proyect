package ar.edu.itba.paw.webapp.form.stats;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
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

    @NotEmpty(message = "Debe haber al menos una estadística")
    @Valid
    private List<TStatsForm> stats = new ArrayList<>();

    public TStatsFormList(){
        super();
    }




}
