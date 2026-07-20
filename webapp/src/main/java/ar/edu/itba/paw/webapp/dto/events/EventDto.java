package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.EventScore;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.event.EventsWithScore;
import ar.edu.itba.paw.models.event.FootballScore;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;


import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;

import static ar.edu.itba.paw.webapp.utils.Utils.NO_TEAM_WINNER;

public class EventDto {

    private String dateString;
    private String time;
    private String location;
    private int participantsJoined;
    private int participantsLimit;
    private Sports sport;
    private EventScore eventScore;
    private int winTeam;
    private boolean hasStatistics;
    private boolean hasFinished;
    private String scheduledAt;

    private final Map<String, URI> links = new HashMap<>();

    public EventDto() {

    }

    public static Function<EventsWithScore, EventDto> mapper(final UriInfo uriInfo) {
        return event -> fromEventWithScore(event, uriInfo);
    }

    public static EventDto fromEvent(final Events event, final UriInfo uriInfo) {
        final EventDto eventDto = new EventDto();

        if (event == null) return eventDto;
        eventDto.dateString = event.getScheduledDateFormatted();
        eventDto.time = event.getScheduledTimeFormatted();
        eventDto.location = event.getLocation();
        eventDto.participantsJoined = event.getParticipantsCount();
        eventDto.participantsLimit = event.getMaxParticipants();
        eventDto.winTeam = NO_TEAM_WINNER;
        eventDto.hasStatistics = false;

        eventDto.sport = event.getSession().getSport();
        eventDto.hasFinished = event.isFinished();
        eventDto.winTeam = NO_TEAM_WINNER;
        if (event.getScheduledAt() != null) {
            eventDto.scheduledAt = event.getScheduledAt().toString();
        }

        if(event.getEvId() != 0){
            eventDto.links.put("self", EventsUriUtils.getEventUri(uriInfo, event.getEvId()));
            eventDto.links.put("participants", UserUriUtils.getEventParticipants(uriInfo, event.getEvId()));
            if (event.getSession() != null) {
                eventDto.links.put("session", ar.edu.itba.paw.webapp.utils.UriUtils.SessionUriUtils.getSessionUri(uriInfo, event.getSession().getsId()));
            }
        }
        return eventDto;
    }


    public static EventDto fromEventWithScore(final EventsWithScore event, final UriInfo uriInfo) {
        final EventDto eventDto = fromEvent(event.getEvents(), uriInfo);
        eventDto.eventScore = event.getEventScore();
        eventDto.hasStatistics = event.getEvents().isAlreadyUploaded();
        eventDto.winTeam = event.getEvents().getWinTeam();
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

    public Sports getSport() {
        return sport;
    }

    public void setSport(Sports sport) {
        this.sport = sport;
    }

    public EventScore getEventScore() {
        return eventScore;
    }

    public void setEventScore(EventScore eventScore) {
        this.eventScore = eventScore;
    }

    public int getWinTeam() {
        return winTeam;
    }

    public void setWinTeam(int winTeam) {
        this.winTeam = winTeam;
    }

    public boolean getHasStatistics() {
        return hasStatistics;
    }

    public boolean getHasFinished() {
        return hasFinished;
    }

    public void setHasFinished(boolean hasFinished) {
        this.hasFinished = hasFinished;
    }

    public void setHasStatistics(boolean hasStatistics) {
        this.hasStatistics = hasStatistics;
    }

    public String getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(String scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Map<String, URI> getLinks() {
        return links;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof EventDto eventDto)) return false;
        return getParticipantsJoined() == eventDto.getParticipantsJoined() && getParticipantsLimit() == eventDto.getParticipantsLimit() && getWinTeam() == eventDto.getWinTeam() && getHasStatistics() == eventDto.getHasStatistics() && getHasFinished() == eventDto.getHasFinished() && Objects.equals(getDateString(), eventDto.getDateString()) && Objects.equals(getTime(), eventDto.getTime()) && Objects.equals(getLocation(), eventDto.getLocation()) && getSport() == eventDto.getSport() && Objects.equals(getEventScore(), eventDto.getEventScore()) && Objects.equals(getLinks(), eventDto.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDateString(), getTime(), getLocation(), getParticipantsJoined(), getParticipantsLimit(), getSport(), getEventScore(), getWinTeam(), getHasStatistics(), getHasFinished(), getLinks());
    }
}
