package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.IOException;
import java.util.Arrays;
import java.util.Map;

@Repository
public class ImageDaoImpl implements ImageDao {


    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insertImage;

    private static RowMapper<byte[]> IMAGE_MAPPER = (rs, rowNum) -> rs.getBytes("content");


    private final String UPDATE_SESSION_IMAGE_SQL = "UPDATE sport_session SET image_id = ? WHERE s_id = ?";
    private final String GET_SESSION_IMAGE_SQL = "SELECT content FROM images as i join sport_session as s on i.image_id = s.image_id WHERE s.s_id = ?;";

    @Autowired
    public ImageDaoImpl(final DataSource dataSource) {
        jdbcTemplate = new JdbcTemplate(dataSource);
        insertImage = new SimpleJdbcInsert(jdbcTemplate)
                .withTableName("images")
                .usingGeneratedKeyColumns("image_id");

    }

    @Override
    public boolean uploadSessionImage(long sessionId, MultipartFile image) {
//        insertSessionImage.execute()

//        Number key = insertImage(image);
//        return jdbcTemplate.query(UPDATE_SESSION_IMAGE_SQL,new Object[] {key,sessionId}, PersistanceUtils.USER_MAPPER).stream().findFirst().isPresent();
        Number key = insertImage(image);
        int rowsAffected = jdbcTemplate.update(UPDATE_SESSION_IMAGE_SQL, key, sessionId);
        return rowsAffected > 0;
    }


    //no se si esta bien usar try catch xq en muchos casos una sesion no tendria imagen pero bueno
    @Override
    public byte[] getSessionImage(long sessionId) {
        try {
            System.out.println("SESSION ID: " + sessionId);
            byte [] img= jdbcTemplate.query(GET_SESSION_IMAGE_SQL, new Object[]{sessionId}, IMAGE_MAPPER).stream().findFirst().get();
            System.out.println("IMAGE SERVICE "+ Arrays.toString(img));
            return img;
        } catch (Exception e) {
            return null;
        }

    }

    private Number insertImage(MultipartFile image) {
        byte[] imageBytes;
        try{
            imageBytes = image.getBytes();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Map<String, Object> values = Map.of("content", imageBytes);
        return insertImage.executeAndReturnKey(values);
    }
}
