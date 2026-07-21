package ar.edu.itba.paw.webapp.dto;

import ar.edu.itba.paw.models.Image;
import ar.edu.itba.paw.webapp.utils.UriUtils.ImageUriUtils;

import javax.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ImageDto {

    private long imageId;
    private Map<String, URI> links = new HashMap<>();

    public static ImageDto fromImage(final UriInfo uriInfo, final Image image){
        final ImageDto imageDto = new ImageDto();
        imageDto.imageId = image.getImageId();
        imageDto.links.put("self", ImageUriUtils.getImageUri(uriInfo, image.getImageId()));
        return imageDto;
    }

    public long getImageId() {
        return imageId;
    }

    public void setImageId(long imageId) {
        this.imageId = imageId;
    }

    public Map<String, URI> getLinks() {
        if (this.links == null) {
            return new HashMap<>();
        }
        return new HashMap<>(this.links);
    }

    public void setLinks(Map<String, URI> links) {
        this.links = links;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ImageDto imageDto)) return false;
        return getImageId() == imageDto.getImageId() && Objects.equals(getLinks(), imageDto.getLinks());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getImageId(), getLinks());
    }
}