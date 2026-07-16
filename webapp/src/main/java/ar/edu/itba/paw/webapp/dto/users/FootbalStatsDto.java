package ar.edu.itba.paw.webapp.dto.users;

import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.profile.ProfileFootballStats;
import ar.edu.itba.paw.models.profile.ProfileStats;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

public class FootbalStatsDto {

    private int totalMatches;
    private float winRate;
    private int wins;
    private int losses;

    private int goals;
    private int assists;
    private int yellowCards;
    private int redCards;
    private int minutesPlayed;

    private final Map<String, URI> links = new HashMap<>();

    public FootbalStatsDto() {

    }

    public static Function<ProfileStats, FootbalStatsDto> mapper(final UriInfo uriInfo) {
        return stats -> fromProfileStats(stats, uriInfo);
    }
    public static FootbalStatsDto fromProfileStats(final ProfileStats stats, final UriInfo uriInfo) {
        final FootbalStatsDto statsDto = new FootbalStatsDto();

        if (stats == null) return statsDto;
        statsDto.totalMatches = stats.getTotalMatches();
        statsDto.winRate = stats.getWinRate();
        statsDto.wins = stats.getWins();
        statsDto.losses = stats.getLosses();

        if (stats.getUser() != null && stats.getUser().getuId() != null) {
            statsDto.links.put("self", UserUriUtils.getUserFootballStatsUri(uriInfo, stats.getUser().getuId()));
        }

        ProfileFootballStats aux = stats instanceof ProfileFootballStats ? (ProfileFootballStats) stats : null;
        if (aux != null) {
            statsDto.goals = aux.getGoals();
            statsDto.assists = aux.getAssists();
            statsDto.yellowCards = aux.getYellowCards();
            statsDto.redCards = aux.getRedCards();
            statsDto.minutesPlayed = aux.getMinutesPlayed();
        }
        return statsDto;
    }

    public int getTotalMatches() {
        return totalMatches;
    }

    public void setTotalMatches(int totalMatches) {
        this.totalMatches = totalMatches;
    }

    public float getWinRate() {
        return winRate;
    }

    public void setWinRate(float winRate) {
        this.winRate = winRate;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

}
