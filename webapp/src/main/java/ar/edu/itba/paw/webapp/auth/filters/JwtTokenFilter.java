package ar.edu.itba.paw.webapp.auth.filters;

import ar.edu.itba.paw.interfaces.UserService;
import ar.edu.itba.paw.models.User;
import ar.edu.itba.paw.webapp.auth.JwtTokenDetails;
import ar.edu.itba.paw.webapp.auth.JwtTokenType;
import ar.edu.itba.paw.webapp.auth.JwtTokenUtil;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.Optional;

@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    private static final String AUTH_HEADER_TYPE = "Bearer";
    private static final Logger LOGGER = LoggerFactory.getLogger(JwtTokenFilter.class);


    // Umbral de renovación: Si al Refresh Token le quedan menos de 5 días, lo rotamos.
    // (Ajusta esto según la duración total de tu refresh token, ej: si dura 30 días, 5 es razonable).
    private static final long REFRESH_THRESHOLD_MILLIS = 5L * 24 * 60 * 60 * 1000;

    private final JwtTokenUtil jwtTokenUtil;
    private final UserDetailsService userDetailsService;
    private final UserService userService;

    @Autowired
    public JwtTokenFilter(final JwtTokenUtil jwtTokenUtil,
                          final UserDetailsService userDetailsService,
                          final UserService userService) {
        this.jwtTokenUtil = jwtTokenUtil;
        this.userDetailsService = userDetailsService;
        this.userService = userService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (!StringUtils.hasText(header) || !header.startsWith(AUTH_HEADER_TYPE)) {
            chain.doFilter(request, response);
            return;
        }

        final String token = header.substring(AUTH_HEADER_TYPE.length() + 1).trim();

        try {

            // Todo: Dejé de usar Optional porque ahora tira excepciones directamente
        // Validar el token | Tira excepciones si es inválido o expiró
        final JwtTokenDetails jwtDetails = jwtTokenUtil.validateTokenAndGetDetails(token);

        if (jwtDetails.getTokenType() == JwtTokenType.ACCESS) {
            final UserDetails userDetails = userDetailsService.loadUserByUsername(jwtDetails.getEmail());
            if (userDetails != null) {
                final UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
            chain.doFilter(request, response);
            return;
        }

        if (jwtDetails.getTokenType() == JwtTokenType.REFRESH) {
            final UserDetails userDetails = userDetailsService.loadUserByUsername(jwtDetails.getEmail());
            Optional<User> maybeUser = Optional.ofNullable(userService.findUserByUsername(userDetails.getUsername()));

            if (maybeUser.isPresent()) {
                User user = maybeUser.get();

                String newAccessToken = jwtTokenUtil.generateAccessToken(user);
                response.setHeader("X-SportTrack-Access-Token", newAccessToken);

                if (shouldRotateRefreshToken(jwtDetails.getExpirationDate())) {
                    String newRefreshToken = jwtTokenUtil.generateRefreshToken(user);
                    response.setHeader("X-SportTrack-Refresh-Token", newRefreshToken);

                    //TODO: Investigar tema WHITELIST de refresh tokens
                }
                response.setStatus(HttpServletResponse.SC_NO_CONTENT); //Todo, que status poner
            } else {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "User not found");
            }
            return;
        }
        //TODO: ¿Hay mejor manera de manejar estas excepciones?
        } catch (ExpiredJwtException e) {
            // CASO A: Venció
            LOGGER.warn("Token expirado: {}", e.getMessage());
            request.setAttribute("specific_auth_error", "Token expired");

        } catch (MalformedJwtException | SignatureException e) {
            // CASO B: Es trucho
            LOGGER.error("Token inválido: {}", e.getMessage());
            request.setAttribute("specific_auth_error", "Invalid token");

        } catch (Exception e) {
            // CASO C: Cualquier otra cosa
            LOGGER.error("Error de auth: {}", e.getMessage());
            request.setAttribute("specific_auth_error", "Authentication failed");
        }

        chain.doFilter(request, response);
    }

    // Helper para calcular si falta poco para vencer
    private boolean shouldRotateRefreshToken(Date expiration) {
        long now = System.currentTimeMillis();
        long timeRemaining = expiration.getTime() - now;
        return timeRemaining < REFRESH_THRESHOLD_MILLIS;
    }
}