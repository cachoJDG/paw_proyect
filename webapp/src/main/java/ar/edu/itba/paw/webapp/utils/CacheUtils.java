package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.*;
import java.util.Date;
import java.util.function.Supplier;

public final class CacheUtils {

    private CacheUtils() {
        throw new AssertionError();
    }

    public static <T> Response buildResponseUsingEtag(Request request, int hashCode, Supplier<T> dto) {
        final CacheControl cacheControl = new CacheControl();
        cacheControl.setNoCache(true);

        final EntityTag eTag = new EntityTag(String.valueOf(hashCode));
        Response.ResponseBuilder response = request.evaluatePreconditions(eTag);

        if (response == null) {
            response = Response.ok(dto.get()).tag(eTag);
            cacheControl.setNoStore(false);
        }

        return response.header(HttpHeaders.VARY, "Accept, Content-Type").cacheControl(cacheControl).build();
    }

    public static Response.ResponseBuilder setMaxAge(Response.ResponseBuilder responseBuilder, int maxAge) {
        final CacheControl cacheControl = new CacheControl();
        cacheControl.setMaxAge(maxAge);
        return responseBuilder.cacheControl(cacheControl);
    }

    //Todo: Parece que es útil si en la BD guardamos un "last modified" timestamp. Sino, no sé si tiene mucho sentido usarlo.
    public static Response buildResponseWithLastModified(Request request, Date lastModified, Supplier<Response.ResponseBuilder> builderSupplier) {
        CacheControl cc = new CacheControl();
        cc.setMaxAge(0);
        cc.setMustRevalidate(true);

        // JAX-RS trunca los milisegundos automáticamente para comparar con el header HTTP
        Response.ResponseBuilder builder = request.evaluatePreconditions(lastModified);

        if (builder == null) {
            builder = builderSupplier.get();
            builder.lastModified(lastModified);
        }

        return builder.cacheControl(cc).build();
    }
}