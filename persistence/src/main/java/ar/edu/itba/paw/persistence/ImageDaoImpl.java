package ar.edu.itba.paw.persistence;

import ar.edu.itba.paw.persistenceinterface.ImageDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.simple.SimpleJdbcInsert;
import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import java.io.IOException;
import java.sql.PreparedStatement;
import java.util.Map;
import java.util.Optional;

@Repository
public class ImageDaoImpl implements ImageDao {


    private final JdbcTemplate jdbcTemplate;
    private final SimpleJdbcInsert insertImage;


    private final String UPDATE_SESSION_IMAGE_SQL = "UPDATE sport_session SET image_id = ? WHERE s_id = ?";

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

        Number key = insertImage(image);
        return jdbcTemplate.query(UPDATE_SESSION_IMAGE_SQL,new Object[] {key,sessionId}, PersistanceUtils.USER_MAPPER).stream().findFirst().isPresent();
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
