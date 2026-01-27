package ar.edu.itba.paw.webapp.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import javax.ws.rs.ext.ContextResolver;
import javax.ws.rs.ext.Provider;

@Provider // Esta anotación es CLAVE para que Jersey la encuentre en el escaneo
public class PawObjectMapper implements ContextResolver<ObjectMapper> {

    final ObjectMapper defaultObjectMapper;

    public PawObjectMapper() {
        defaultObjectMapper = createDefaultMapper();
    }

    @Override
    public ObjectMapper getContext(Class<?> type) {
        return defaultObjectMapper;
    }

    private static ObjectMapper createDefaultMapper() {
        final ObjectMapper mapper = new ObjectMapper();

        // 1. Registrar el módulo para manejar LocalDate / LocalDateTime
        mapper.registerModule(new JavaTimeModule());

        // 2. Desactivar que las fechas se escriban como timestamps numéricos
        // Esto hace que salgan como ISO-8601 ("2023-01-27")
        mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);

        // 3. (Opcional pero recomendado) Ignorar propiedades desconocidas para que no explote
        // mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        return mapper;
    }
}