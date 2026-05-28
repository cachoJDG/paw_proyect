package ar.edu.itba.paw.webapp.dto.events;

import ar.edu.itba.paw.models.Sports;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.models.event.EventScore;
import ar.edu.itba.paw.models.event.Events;
import ar.edu.itba.paw.models.event.EventsWithScore;
import ar.edu.itba.paw.webapp.utils.UriUtils.EventsUriUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.UserUriUtils;


import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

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



    private final Map<String, URI> links = new HashMap<>();

    public EventDto() {

    }

    public static Function<EventsWithScore, EventDto> mapper(final UriInfo uriInfo) {
        return event -> fromEventWithScore(event, uriInfo);
    }



    public static EventDto fromEventWithScore(final EventsWithScore event, final UriInfo uriInfo) {
        final EventDto eventDto = new EventDto();

        if (event == null) return eventDto;
        eventDto.dateString = event.getEvents().getScheduledDateFormatted();
        eventDto.time = event.getEvents().getScheduledTimeFormatted();
        eventDto.location = event.getEvents().getLocation();
        eventDto.participantsJoined = event.getEvents().getParticipantsCount();
        eventDto.participantsLimit = event.getEvents().getMaxParticipants();
        eventDto.eventScore = event.getEventScore();
        eventDto.sport = event.getSport();



        // Primary self link
        if(event.getEvents().getEvId() != 0){
            eventDto.links.put("self", EventsUriUtils.getEventUri(uriInfo, event.getEvents().getEvId()));
            eventDto.links.put("participants", UserUriUtils.getEventParticipants(uriInfo, event.getEvents().getEvId()));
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
