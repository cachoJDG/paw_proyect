package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;


import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

public class EventDto {

    private String dateString;
    private String time;
    private String location;
    private int participantsJoined;
    private int participantsLimit;
    private int team1Score;
    private int team2Score;
    private int winTeam;
    private boolean hasStatistics;



    private final Map<String, URI> links = new HashMap<>();

    public EventDto() {

    }

    public static Function<Events, EventDto> mapper(final UriInfo uriInfo) {
        return event -> fromEvent(event, uriInfo);
    }
    public static EventDto fromEvent(final Events event, final UriInfo uriInfo) {
        final EventDto eventDto = new EventDto();

        if (event == null) return eventDto;
        eventDto.dateString = event.getScheduledDateFormatted();
        eventDto.time = event.getScheduledTimeFormatted();
        eventDto.location = event.getLocation();
        eventDto.participantsJoined = event.getParticipantsCount();
        eventDto.participantsLimit = event.getMaxParticipants();


        //TODO GET EVENT SCORE
       // eventDto.team1Score = event




        // Primary self link
        if(event.getEvId() != 0){
            eventDto.links.put("self", EventsUriUtils.getEventUri(uriInfo, event.getEvId()));
        }


        return eventDto;
    }

    public String getDateString() {
        return dateString;
    }

    public void setDateString(String dateString) {
        this.dateString = dateString;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getParticipantsJoined() {
        return participantsJoined;
    }

    public void setParticipantsJoined(int participantsJoined) {
        this.participantsJoined = participantsJoined;
    }

    public int getParticipantsLimit() {
        return participantsLimit;
    }

    public void setParticipantsLimit(int participantsLimit) {
        this.participantsLimit = participantsLimit;
    }

    public int getTeam1Score() {
        return team1Score;
    }

    public void setTeam1Score(int team1Score) {
        this.team1Score = team1Score;
    }

    public int getTeam2Score() {
        return team2Score;
    }

    public void setTeam2Score(int team2Score) {
        this.team2Score = team2Score;
    }

    public int getWinTeam() {
        return winTeam;
    }

    public void setWinTeam(int winTeam) {
        this.winTeam = winTeam;
    }

    public boolean isHasStatistics() {
        return hasStatistics;
    }

    public void setHasStatistics(boolean hasStatistics) {
        this.hasStatistics = hasStatistics;
    }

    public Map<String, URI> getLinks() {
        return links;
    }
}
