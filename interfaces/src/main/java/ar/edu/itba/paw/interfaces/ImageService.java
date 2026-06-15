package ar.edu.itba.paw.interfaces;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageService {

    void uploadProfileImage(UUID userId, MultipartFile image);

    Optional<byte[]> getProfileImage(UUID userId);

    public void uploadSessionImage(long sessionId, MultipartFile image);

    Image getSessionImage(long sessionId);

    public void uploadUserImage(UUID userId, MultipartFile image);

    byte[] getUserImage(UUID userId);
}
