package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Image;

public interface ImageService {

    Image createImage(byte[] image, String mimeType);

    Image getImageById(long imageId);

    boolean exists(long imageId);
}
