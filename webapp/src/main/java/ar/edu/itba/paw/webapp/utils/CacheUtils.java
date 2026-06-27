package ar.edu.itba.paw.webapp.utils;

import javax.ws.rs.core.*;
import java.util.Date;
import java.util.function.Supplier;

public final class CacheUtils {

    private CacheUtils() {
        throw new AssertionError();
    }

    public static Response buildResponseWithEtag(Request request, EntityTag eTag, Supplier<Response.ResponseBuilder> builderSupplier) {
        CacheControl cc = new CacheControl();
        cc.setMaxAge(0);
        cc.setMustRevalidate(true);
        // cc.setPrivate(true); // Descomentar si la info es privada por usuario

        Response.ResponseBuilder builder = request.evaluatePreconditions(eTag);

        //Si builder es null, significa que NO hay caché válida (o no mandó header).
        if (builder == null) {
            builder = builderSupplier.get();
            builder.tag(eTag);
        }

        return builder.cacheControl(cc).build();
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