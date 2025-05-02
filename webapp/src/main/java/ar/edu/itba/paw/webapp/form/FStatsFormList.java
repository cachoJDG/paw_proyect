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

    /// TODO SACAR ESTO, TENDRIA QUE SER DINAMICO O ALGO ASI DEPENDIENDO DE LOS JUGADORES
    /*
    esto hay que hacerlo xq en el jsp yo estoy FELIZMENTE iterando por la lista stats, y de ahi agarrando cosas
    y esto no se puede hacer si la lista esta vacia.
     */
    public FStatsFormList(){
        stats.add(new FStatsForm());
        stats.add(new FStatsForm());
        stats.add(new FStatsForm());
        stats.add(new FStatsForm());

        this.winTeam = 0;
    }


}
