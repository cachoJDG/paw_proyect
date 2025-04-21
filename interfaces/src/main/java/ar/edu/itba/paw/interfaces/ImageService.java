package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface ImageService {

    boolean uploadProfileImage(long userId, MultipartFile image);

    byte[] getProfileImage(long userId);

    public boolean uploadSessionImage(long sessionId, MultipartFile image);

    byte[] getSessionImage(long sessionId);
}
