//package ar.edu.itba.paw.webapp.controller.resources;
//
//import ar.edu.itba.paw.interfaces.ImageService;
//import ar.edu.itba.paw.interfaces.exceptions.notfound.ImageNotFoundException;
//import ar.edu.itba.paw.webapp.utils.UriUtils.ImageUriUtils;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Component;
//
//import javax.ws.rs.GET;
//import javax.ws.rs.Path;
//import javax.ws.rs.PathParam;
//import javax.ws.rs.Produces;
//import javax.ws.rs.core.Context;
//import javax.ws.rs.core.HttpHeaders;
//import javax.ws.rs.core.Response;
//import javax.ws.rs.core.UriInfo;
//import java.util.Optional;
//import java.util.UUID;
//
//@Path(ImageUriUtils.IMAGES)
//@Component
//public class ImageResource {
//
//    private final ImageService imageService;
//
//    @Context
//    private UriInfo uriInfo;
//
//    @Autowired
//    public ImageResource(final ImageService imageService){
//        this.imageService = imageService;
//    }
//
//    //Todo: check CACHE
//    @GET
//    @Path("/{uuid:[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}}")
//    //Todo: revisar si guardar el tipo de imagen en la bd.
//    @Produces("image/jpeg")
//    public Response getUserImage(@PathParam("uuid") UUID uuid) {
//        final byte[] imageData = imageService.getUserImage(uuid);
//
//        final Response.ResponseBuilder responseBuilder = Response
//                .ok(imageData)
//                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"profilepicture.jpg\"");
//
//        return responseBuilder.build();
//    }
// TODO: se usará este resource?
//}
