package ar.edu.itba.paw.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface ImageService {
    public boolean uploadSessionImage(long sessionId, MultipartFile image);

    Object getSessionImage(long sessionId);
}
