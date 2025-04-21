package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;
import java.util.UUID;

public interface ImageService {

    boolean uploadProfileImage(UUID userId, MultipartFile image);

    byte[] getProfileImage(UUID userId);

    public boolean uploadSessionImage(long sessionId, MultipartFile image);

    byte[] getSessionImage(long sessionId);
}
