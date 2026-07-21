package ar.edu.itba.paw.webapp.controller;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;

@Path("/api/ping")
public class Ping {

    @GET public Response ping() {
        return Response.ok("pong").build();
    }
}
