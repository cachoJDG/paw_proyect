package ar.edu.itba.paw.persistenceinterface;

import org.springframework.web.multipart.MultipartFile;
public interface ImageDao {


    boolean uploadSessionImage(long sessionId, MultipartFile image);

    byte[] getSessionImage(long sessionId);
}
