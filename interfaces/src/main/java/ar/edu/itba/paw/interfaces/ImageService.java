package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageService {

    void uploadProfileImage(UUID userId, MultipartFile image);

    Optional<byte[]> getProfileImage(UUID userId);

    public void uploadSessionImage(long sessionId, MultipartFile image);

    Optional<byte[]> getSessionImage(long sessionId);

    public void uploadUserImage(UUID userId, MultipartFile image);

    Optional<byte[]> getUserImage(UUID userId);
}
