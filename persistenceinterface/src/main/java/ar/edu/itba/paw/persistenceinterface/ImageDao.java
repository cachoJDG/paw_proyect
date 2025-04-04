package ar.edu.itba.paw.persistenceinterface;

import java.util.Optional;
import org.springframework.web.multipart.MultipartFile;
public interface ImageDao {


    boolean uploadSessionImage(long sessionId, MultipartFile image);
}
