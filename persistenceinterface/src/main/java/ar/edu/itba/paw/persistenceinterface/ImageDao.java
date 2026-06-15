package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageDao {

    boolean uploadProfileImage(UUID userId, byte[] image, String mimeType);

    Optional<byte[]> getProfileImage(UUID userId);

    Optional<Image> uploadSessionImage(long sessionId,  byte[] image, String mimeType);

    Optional<Image> updateSessionImage(long sessionId,  byte[] image, String mimeType);

    Optional<Image> getSessionImage(long sessionId);

    boolean uploadUserImage(UUID userId, byte[] image, String mimeType);

    Optional<byte[]> getUserImage(UUID userId);
}
