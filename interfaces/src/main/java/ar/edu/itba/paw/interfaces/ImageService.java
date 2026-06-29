package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageService {

    //void uploadProfileImage(UUID userId, byte[] image, String mimeType);

    //Optional<byte[]> getProfileImage(UUID userId);

    //boolean uploadSessionImage(long sessionId, byte[] image, String mimeType);

    Image createImage(byte[] image, String mimeType);

    Image getImageById(long imageId);

    //Image getSessionImage(long sessionId);

   // boolean uploadUserImage(UUID userId, byte[] image, String mimeType);

   // Image getUserImage(UUID userId);

    boolean exists(long imageId);
}
