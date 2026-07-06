package ar.edu.itba.paw.webapp.controller.resources;

import ar.edu.itba.paw.interfaces.ImageService;
import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.webapp.dto.ImageDto;
import ar.edu.itba.paw.webapp.form.rest.UploadImageForm;
import ar.edu.itba.paw.webapp.utils.CacheUtils;
import ar.edu.itba.paw.webapp.utils.UriUtils.ImageUriUtils;
import ar.edu.itba.paw.webapp.utils.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.*;

@Path(ImageUriUtils.IMAGES)
@Component
public class ImageResource {

    private final ImageService imageService;

    @Context
    private UriInfo uriInfo;

    @Autowired
    public ImageResource(final ImageService imageService) {
        this.imageService = imageService;
    }

    //Todo: Check cache! (in users too)

    //TODO JUAMBA esto es "getSessionImage" por alguna razon? o anda para usuarios tmb el get este
    @GET
    @Path("{id:\\d+}")
    public Response getSessionImage(@PathParam("id") long imageId) {

        Image image = imageService.getImageById(imageId);

        String extension = "image/png".equals(image.getImageType()) ? ".png" : ".jpg";
        String filename = Utils.IMAGE_FILENAME_PREFIX + imageId + extension;

        Response.ResponseBuilder responseBuilder = Response.ok(image.getContent())
                .type(image.getImageType())
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"");

        return CacheUtils.setMaxAge(responseBuilder, Utils.IMAGE_MAX_AGE).build();
    }

    @POST
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    //Todo: solo para errores, ¿está bien?
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadSessionImage(@Valid @BeanParam UploadImageForm uploadImageForm){
        Image image = imageService.createImage(uploadImageForm.getBytes(),
                uploadImageForm.getFormDataBodyPart().getMediaType().toString());

        final ImageDto imageDto = ImageDto.fromImage(uriInfo, image);
        return Response.created(ImageUriUtils.getImageUri(uriInfo, image.getImageId()))
                .entity(imageDto)
                .build();
    }


}