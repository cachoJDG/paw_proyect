package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageDao {

   // boolean uploadProfileImage(UUID userId, byte[] image, String mimeType);

  //  Optional<byte[]> getProfileImage(UUID userId);

   // Optional<Image> uploadSessionImage(long sessionId,  byte[] image, String mimeType);

    Optional<Image> createImage(byte[] image, String mimeType);

    Optional<Image> getImageById(long imageId);

   // Optional<Image> updateSessionImage(long sessionId,  byte[] image, String mimeType);

  //  Optional<Image> getSessionImage(long sessionId);

  //  Optional<Image> uploadUserImage(UUID userId, byte[] image, String mimeType);

  //  Optional<Image> updateUserImage(UUID userId, byte[] image, String mimeType);

  //  Optional<Image> getUserImage(UUID userId);

    boolean exists(long imageId);
}
