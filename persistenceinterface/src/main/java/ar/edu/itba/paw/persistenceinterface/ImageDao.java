package ar.edu.itba.paw.persistenceinterface;

import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

import java.util.UUID;

public interface ImageDao {

    boolean uploadProfileImage(UUID userId, MultipartFile image);

    byte[] getProfileImage(UUID userId);

    boolean uploadSessionImage(long sessionId, MultipartFile image);

    byte[] getSessionImage(long sessionId);

    boolean uploadUserImage(UUID userId, MultipartFile image);

    byte[] getUserImage(UUID userId);
}
