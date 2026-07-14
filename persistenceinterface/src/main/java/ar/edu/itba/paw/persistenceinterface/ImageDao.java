package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Image;
import java.util.Optional;


public interface ImageDao {

    Optional<Image> createImage(byte[] image, String mimeType);

    Optional<Image> getImageById(long imageId);

    boolean exists(long imageId);
}
