package ar.edu.itba.paw.webapp.dto.events;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

public class EventStatBaseDto {
    private final Map<String, URI> links = new HashMap<>();
    private String userMail;
    private EventStatDetailDto stats;
}
