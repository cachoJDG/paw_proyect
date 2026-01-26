package ar.edu.itba.paw.webapp.auth;

import ar.edu.itba.paw.models.User;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.util.FileCopyUtils;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtTokenUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenUtil.class);

    private static final int ACCESS_TOKEN_EXPIRATION_MINUTES = 15;
    private static final int REFRESH_TOKEN_EXPIRATION_DAYS = 30;

    private final Key jwtSecretKey;

    @Autowired
    public JwtTokenUtil(@Value("classpath:jwtSecret.key") Resource jwtKeyResource) throws IOException {
        this.jwtSecretKey = Keys.hmacShaKeyFor(
                FileCopyUtils.copyToString(new InputStreamReader(jwtKeyResource.getInputStream()))
                        .getBytes(StandardCharsets.UTF_8)
        );
    }

    public String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();

        // TODO: Ver si hay que agregar más claims
        claims.put("id", user.getuId()); // Asumo que tu User tiene getId()
        claims.put("tokenType", JwtTokenType.ACCESS);

        return createToken(claims, user.getMail(), ACCESS_TOKEN_EXPIRATION_MINUTES * 60 * 1000L);
    }

    public String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getuId());
        claims.put("tokenType", JwtTokenType.REFRESH);

        // Días a ms
        long expirationTime = REFRESH_TOKEN_EXPIRATION_DAYS * 24 * 60 * 60 * 1000L;

        return createToken(claims, user.getMail(), expirationTime);
    }

    private String createToken(Map<String, Object> claims, String subject, long expirationMillis) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationMillis))
                .signWith(jwtSecretKey, SignatureAlgorithm.HS512)
                .compact();
    }

    // Devuelve null si el token no es válido o ha expirado
    public JwtTokenDetails validateTokenAndGetDetails(String token) {
        try {
            final Claims claims = Jwts.parserBuilder()
                    .setSigningKey(jwtSecretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // Esto asegura que tu aplicación use tus propios tipos de datos.
            return new JwtTokenDetails.Builder()
                    .setToken(token)
                    .setEmail(claims.getSubject())
                    .setId(String.valueOf(claims.get("id", Integer.class))) // Todo: Guardo como string?
                    .setTokenType(JwtTokenType.valueOf(claims.get("tokenType", String.class)))
                    .setExpirationDate(claims.getExpiration())
                    .build();

        } catch (SignatureException e) {
            LOGGER.error("Firma JWT inválida: {}", e.getMessage());
        } catch (MalformedJwtException e) {
            LOGGER.error("Token JWT malformado: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            LOGGER.warn("El token JWT ha expirado: {}", e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Error validando JWT: {}", e.getMessage());
        }
        return null;
    }
}