package ar.edu.itba.paw.interfaces;

import org.springframework.objenesis.instantiator.util.UnsafeUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

public interface ImageService {
    public boolean uploadSessionImage(long sessionId, MultipartFile image);

    byte[] getSessionImage(long sessionId);

    public boolean uploadUserImage(UUID userId, MultipartFile image);

    byte[] getUserImage(UUID userId);
}
