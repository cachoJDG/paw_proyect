package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageService {

    void uploadProfileImage(UUID userId, byte[] image, String mimeType);

    Optional<byte[]> getProfileImage(UUID userId);

    public boolean uploadSessionImage(long sessionId, byte[] image, String mimeType);

    Image getSessionImage(long sessionId);

    public void uploadUserImage(UUID userId, byte[] image, String mimeType);

    byte[] getUserImage(UUID userId);
}
