package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriBuilder;
import javax.ws.rs.core.UriInfo;

public class PaginationUtils {

    private PaginationUtils() {
        throw new AssertionError();
    }

    public static void addPagingLinks(Response.ResponseBuilder responseBuilder,
                                      int page,
                                      int lastPage,
                                      UriInfo uriInfo) {

        final UriBuilder uriBuilder = uriInfo.getRequestUriBuilder();

        responseBuilder.link(uriBuilder.replaceQueryParam("page", 1).build(), "first");
        responseBuilder.link(uriBuilder.replaceQueryParam("page", lastPage).build(), "last");
        if (page < lastPage) {
            responseBuilder.link(uriBuilder.replaceQueryParam("page", page + 1).build(), "next");
        }
        if (page > 1) {
            responseBuilder.link(uriBuilder.replaceQueryParam("page", page - 1).build(), "prev");
        }

    }
}