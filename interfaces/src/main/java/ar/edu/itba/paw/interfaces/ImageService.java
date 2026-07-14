package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageService {



    Image createImage(byte[] image, String mimeType);

    Image getImageById(long imageId);


    boolean exists(long imageId);
}
