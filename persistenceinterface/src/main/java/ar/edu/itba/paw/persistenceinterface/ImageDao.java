package ar.edu.itba.paw.persistenceinterface;

import ar.edu.itba.paw.models.Image;
import org.springframework.web.multipart.MultipartFile;

import java.util.Optional;
import java.util.UUID;

public interface ImageDao {

    boolean uploadProfileImage(UUID userId, MultipartFile image);

    Optional<byte[]> getProfileImage(UUID userId);

    boolean uploadSessionImage(long sessionId, MultipartFile image);

    Optional<Image> getSessionImage(long sessionId);

    boolean uploadUserImage(UUID userId, MultipartFile image);

    Optional<byte[]> getUserImage(UUID userId);
}
